package com.att.tdp.issueflow.audit;

import com.att.tdp.issueflow.model.AuditLog;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.AuditLogRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    // This Pointcut listens to any method starting with 'create', 'update', or 'softDelete' in the service package
    @AfterReturning(
            pointcut = "execution(* com.att.tdp.issueflow.service.*.create*(..)) || " +
                    "execution(* com.att.tdp.issueflow.service.*.update*(..)) || " +
                    "execution(* com.att.tdp.issueflow.service.*.softDelete*(..))",
            returning = "result"
    )
    public void logAction(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String action = determineAction(methodName);
        String entityType = determineEntityType(joinPoint.getTarget().getClass().getSimpleName());

        // Try to extract ID if the result is an entity (like Ticket or Project)
        Long entityId = extractIdFromEntity(result);

        // Get the current logged-in user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long performedBy = null;
        String actor = "SYSTEM";

        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            // Find the user ID from the database based on the JWT username
            userRepository.findByUsername(auth.getName()).ifPresent(user -> {
            });

            User currentUser = userRepository.findByUsername(auth.getName()).orElse(null);
            if (currentUser != null) {
                performedBy = currentUser.getId();
                actor = "USER";
            }
        }

        AuditLog log = AuditLog.builder()
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .performedBy(performedBy)
                .actor(actor)
                .timestamp(OffsetDateTime.now())
                .details("Method executed: " + methodName)
                .build();

        auditLogRepository.save(log);
    }

    private String determineAction(String methodName) {
        if (methodName.startsWith("create")) return "CREATE";
        if (methodName.startsWith("update")) return "UPDATE";
        if (methodName.startsWith("softDelete")) return "DELETE";
        return "UNKNOWN";
    }

    private String determineEntityType(String serviceClassName) {
        // e.g., "TicketService" -> "TICKET"
        return serviceClassName.replace("Service", "").toUpperCase();
    }

    private Long extractIdFromEntity(Object entity) {
        if (entity == null) return null;
        try {
            // Use reflection to get the ID getter method
            return (Long) entity.getClass().getMethod("getId").invoke(entity);
        } catch (Exception e) {
            // Ignore if the entity doesn't have a standard getId() method
            return null;
        }
    }
}