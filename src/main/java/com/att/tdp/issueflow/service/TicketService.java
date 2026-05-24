package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.TicketCreateRequest;
import com.att.tdp.issueflow.dto.TicketUpdateRequest;
import com.att.tdp.issueflow.model.*;
import com.att.tdp.issueflow.repository.ProjectRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import com.att.tdp.issueflow.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    public List<Ticket> getTicketsByProject(Long projectId) {
        return ticketRepository.findByProjectId(projectId);
    }

    public Ticket getTicketById(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
    }

    public Ticket createTicket(TicketCreateRequest request) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        User assignee;
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));
        } else {
            // Auto-assign to the least loaded DEVELOPER
            assignee = autoAssign(project.getId());
        }

        Ticket ticket = Ticket.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus())
                .priority(request.getPriority())
                .type(request.getType())
                .project(project)
                .assignee(assignee)
                .dueDate(request.getDueDate())
                .isOverdue(false)
                .isDeleted(false)
                .build();

        Ticket savedTicket = ticketRepository.save(ticket);

        // Audit log with actor = SYSTEM
        if (request.getAssigneeId() == null && savedTicket.getAssignee() != null) {
            AuditLog systemLog = new AuditLog();
            systemLog.setEntityId(savedTicket.getId());
            systemLog.setEntityType("TICKET");
            systemLog.setAction("AUTO_ASSIGN");
            systemLog.setActor("SYSTEM");
            systemLog.setTimestamp(java.time.OffsetDateTime.now());
            systemLog.setDetails("Ticket auto-assigned to " + savedTicket.getAssignee().getUsername());
            auditLogRepository.save(systemLog);
        }

        return savedTicket;
    }

    public Ticket updateTicket(Long ticketId, TicketUpdateRequest request) {
        Ticket ticket = getTicketById(ticketId);

        // A ticket cannot be updated once it's DONE
        if (ticket.getStatus() == Status.DONE) {
            throw new IllegalStateException("Cannot update a ticket that is DONE");
        }

        if (request.getTitle() != null) ticket.setTitle(request.getTitle());
        if (request.getDescription() != null) ticket.setDescription(request.getDescription());
        if (request.getPriority() != null && request.getPriority() != ticket.getPriority()) {
            ticket.setPriority(request.getPriority());
            // Manual priority change resets the auto-escalation state
            ticket.setOverdue(false);
        }
        if (request.getDueDate() != null) ticket.setDueDate(request.getDueDate());

        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new RuntimeException("Assignee not found"));
            ticket.setAssignee(assignee);
        }

        // Prevent transition to DONE if there are unresolved blockers
        if (request.getStatus() != null && request.getStatus() == Status.DONE && ticket.getStatus() != Status.DONE) {
            // Null check just in case the set is not initialized
            if (ticket.getBlockedBy() != null) {
                boolean hasUnresolvedBlockers = ticket.getBlockedBy().stream()
                        .anyMatch(blocker -> blocker.getStatus() != Status.DONE);

                if (hasUnresolvedBlockers) {
                    throw new IllegalStateException("Cannot transition ticket to DONE. There are unresolved blocking tickets.");
                }
            }
        }

        // Validate Status Transition (must move forward) and apply it
        if (request.getStatus() != null && request.getStatus() != ticket.getStatus()) {
            validateStatusTransition(ticket.getStatus(), request.getStatus());
            ticket.setStatus(request.getStatus());
        }

        // Optimistic locking (@Version) will automatically throw ObjectOptimisticLockingFailureException
        // if another user updated this ticket concurrently
        return ticketRepository.save(ticket);
    }

    public void softDeleteTicket(Long ticketId) {
        Ticket ticket = getTicketById(ticketId);
        ticket.setDeleted(true);
        ticketRepository.save(ticket);
    }

    public List<Ticket> getDeletedTickets(Long projectId) {
        return ticketRepository.findByProjectIdAndIsDeletedTrue(projectId);
    }

    public void restoreTicket(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        ticket.setDeleted(false);
        ticketRepository.save(ticket);
    }

    private void validateStatusTransition(Status current, Status next) {
        // Simple mapping to enforce forward-only transitions
        int currentIndex = current.ordinal();
        int nextIndex = next.ordinal();

        if (nextIndex <= currentIndex) {
            throw new IllegalStateException(
                    "Invalid status transition from " + current + " to " + next + ". Status may only move forward."
            );
        }
    }

    private User autoAssign(Long projectId) {
        // Find all DEVELOPERS
        List<User> developers = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.DEVELOPER)
                .toList();

        if (developers.isEmpty()) {
            return null;
        }

        // Find the developer with the least open tickets in this project
        // In case of a tie, the oldest registration (lowest ID) wins
        return developers.stream()
                .min(Comparator.comparingLong((User u) -> ticketRepository.countOpenTicketsByAssigneeAndProject(u.getId(), projectId))
                        .thenComparing(User::getId))
                .orElse(null);
    }
}