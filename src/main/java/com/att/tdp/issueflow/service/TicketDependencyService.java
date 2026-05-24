package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.DependencyRequest;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketDependencyService {

    private final TicketRepository ticketRepository;

    public void addDependency(Long ticketId, DependencyRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

        Ticket blocker = ticketRepository.findById(request.getBlockedBy())
                .orElseThrow(() -> new RuntimeException("Blocker ticket not found with id: " + request.getBlockedBy()));

        // Both tickets must belong to the same project
        if (!ticket.getProject().getId().equals(blocker.getProject().getId())) {
            throw new IllegalArgumentException("Both tickets must belong to the same project");
        }

        // Prevent a ticket from blocking itself
        if (ticket.getId().equals(blocker.getId())) {
            throw new IllegalArgumentException("A ticket cannot block itself");
        }

        ticket.getBlockedBy().add(blocker);
        ticketRepository.save(ticket);
    }

    public List<Ticket> getDependencies(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

        // Return as a List
        return new ArrayList<>(ticket.getBlockedBy());
    }

    public void removeDependency(Long ticketId, Long blockerId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

        Ticket blocker = ticketRepository.findById(blockerId)
                .orElseThrow(() -> new RuntimeException("Blocker ticket not found with id: " + blockerId));

        ticket.getBlockedBy().remove(blocker);
        ticketRepository.save(ticket);
    }
}