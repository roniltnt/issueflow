package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.TicketCreateRequest;
import com.att.tdp.issueflow.dto.TicketUpdateRequest;
import com.att.tdp.issueflow.model.*;
import com.att.tdp.issueflow.repository.AuditLogRepository;
import com.att.tdp.issueflow.repository.ProjectRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private TicketService ticketService;

    private Project mockProject;
    private User dev1;
    private User dev2;

    @BeforeEach
    void setUp() {
        mockProject = Project.builder().id(1L).name("Test Project").build();

        dev1 = User.builder().id(10L).username("dev1").role(Role.DEVELOPER).build();
        dev2 = User.builder().id(20L).username("dev2").role(Role.DEVELOPER).build();
    }

    @Test
    void createTicket_WithNoAssignee_ShouldAutoAssignToLeastLoadedDeveloper() {
        // Arrange
        TicketCreateRequest request = new TicketCreateRequest();
        request.setTitle("Auto Assign Test");
        request.setStatus(Status.TODO);
        request.setPriority(Priority.HIGH);
        request.setType(TicketType.BUG);
        request.setProjectId(1L);
        // assigneeId is deliberately left null

        when(projectRepository.findById(1L)).thenReturn(Optional.of(mockProject));
        // Return our two developers
        when(userRepository.findAll()).thenReturn(List.of(dev1, dev2));

        // dev1 has 5 open tickets, dev2 has only 1.
        // Therefore, dev2 should be auto-assigned.
        when(ticketRepository.countOpenTicketsByAssigneeAndProject(10L, 1L)).thenReturn(5L);
        when(ticketRepository.countOpenTicketsByAssigneeAndProject(20L, 1L)).thenReturn(1L);

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Ticket createdTicket = ticketService.createTicket(request);

        // Assert
        assertNotNull(createdTicket.getAssignee());
        assertEquals(20L, createdTicket.getAssignee().getId(), "dev2 should be auto-assigned because they have a lower workload");
    }

    @Test
    void updateTicket_InvalidStatusTransition_ShouldThrowException() {
        // Arrange
        Ticket existingTicket = Ticket.builder()
                .id(100L)
                .status(Status.IN_PROGRESS)
                .build();

        when(ticketRepository.findById(100L)).thenReturn(Optional.of(existingTicket));

        TicketUpdateRequest updateRequest = new TicketUpdateRequest();
        // Trying to move backwards from IN_PROGRESS to TODO
        updateRequest.setStatus(Status.TODO);

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            ticketService.updateTicket(100L, updateRequest);
        });

        assertTrue(exception.getMessage().contains("Status may only move forward"), "Should reject backward status transition");
        // Verify save was never called
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void updateTicket_ToDone_WithUnresolvedBlockers_ShouldThrowException() {
        // Arrange
        Ticket blockingTicket = Ticket.builder().id(200L).status(Status.IN_PROGRESS).build();

        Ticket targetTicket = Ticket.builder()
                .id(100L)
                .status(Status.IN_REVIEW)
                .blockedBy(Set.of(blockingTicket)) // This ticket is blocked by a ticket that is not DONE
                .build();

        when(ticketRepository.findById(100L)).thenReturn(Optional.of(targetTicket));

        TicketUpdateRequest updateRequest = new TicketUpdateRequest();
        updateRequest.setStatus(Status.DONE); // Trying to close it

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            ticketService.updateTicket(100L, updateRequest);
        });

        assertTrue(exception.getMessage().contains("unresolved blocking tickets"), "Should reject closing a blocked ticket");
    }
}