package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.model.Priority;
import com.att.tdp.issueflow.model.Status;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.repository.AuditLogRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EscalationSchedulerTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private EscalationSchedulerService escalationScheduler;

    @Test
    void processOverdueTickets_ShouldPromotePriorityAndSetOverdueFlag() {
        // Arrange
        Ticket highTicket = Ticket.builder()
                .id(1L)
                .status(Status.IN_PROGRESS)
                .priority(Priority.HIGH)
                .dueDate(OffsetDateTime.now().minusDays(1)) // In the past
                .isOverdue(false)
                .build();

        Ticket criticalTicket = Ticket.builder()
                .id(2L)
                .status(Status.TODO)
                .priority(Priority.CRITICAL)
                .dueDate(OffsetDateTime.now().minusDays(2))
                .isOverdue(false) // Needs to be flagged
                .build();

        when(ticketRepository.findOverdueTickets(any(OffsetDateTime.class)))
                .thenReturn(List.of(highTicket, criticalTicket));

        // Act
        escalationScheduler.processOverdueTickets();

        // Assert
        // Ticket 1: HIGH -> CRITICAL
        assertEquals(Priority.CRITICAL, highTicket.getPriority());

        // Ticket 2: CRITICAL -> stays CRITICAL, but isOverdue flag turns true
        assertEquals(Priority.CRITICAL, criticalTicket.getPriority());
        assertTrue(criticalTicket.isOverdue());

        // Verify that save was called twice (once for each updated ticket)
        verify(ticketRepository, times(2)).save(any(Ticket.class));
        // Verify Audit Log was created twice
        verify(auditLogRepository, times(2)).save(any());
    }
}