package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.model.AuditLog;
import com.att.tdp.issueflow.model.Priority;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.repository.AuditLogRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EscalationSchedulerService {

    private final TicketRepository ticketRepository;
    private final AuditLogRepository auditLogRepository;

    // This job runs automatically.
    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void processOverdueTickets() {
        OffsetDateTime now = OffsetDateTime.now();
        List<Ticket> overdueTickets = ticketRepository.findOverdueTickets(now);

        if (overdueTickets.isEmpty()) {
            // Nothing to do
            return;
        }

        log.info("Starting Escalation Job. Found {} overdue tickets.", overdueTickets.size());

        for (Ticket ticket : overdueTickets) {
            boolean isChanged = false;
            Priority oldPriority = ticket.getPriority();

            // Handle Priority Promotion
            if (ticket.getPriority() != Priority.CRITICAL) {
                ticket.setPriority(promotePriority(ticket.getPriority()));
                isChanged = true;
            }

            // Set isOverdue flag if it reached CRITICAL and is still past due
            if (ticket.getPriority() == Priority.CRITICAL && !ticket.isOverdue()) {
                ticket.setOverdue(true);
                isChanged = true;
            }

            // Save and Audit if any change occurred
            if (isChanged) {
                ticketRepository.save(ticket);

                AuditLog auditLog = AuditLog.builder()
                        .action("ESCALATE")
                        .entityType("TICKET")
                        .entityId(ticket.getId())
                        .performedBy(null) // System action
                        .actor("SYSTEM")
                        .timestamp(now)
                        .details("Auto-escalated ticket. Priority changed from " + oldPriority + " to " + ticket.getPriority())
                        .build();

                auditLogRepository.save(auditLog);

                log.info("Ticket {} escalated to {}", ticket.getId(), ticket.getPriority());
            }
        }
    }

    private Priority promotePriority(Priority currentPriority) {
        return switch (currentPriority) {
            case LOW -> Priority.MEDIUM;
            case MEDIUM -> Priority.HIGH;
            case HIGH, CRITICAL -> Priority.CRITICAL;
        };
    }
}