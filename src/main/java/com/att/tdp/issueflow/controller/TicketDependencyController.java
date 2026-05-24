package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.DependencyRequest;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.service.TicketDependencyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets/{ticketId}/dependencies")
@RequiredArgsConstructor
public class TicketDependencyController {

    private final TicketDependencyService dependencyService;

    // POST /tickets/:ticketId/dependencies - Add a dependency
    @PostMapping
    public ResponseEntity<Void> addDependency(
            @PathVariable Long ticketId,
            @Valid @RequestBody DependencyRequest request) {
        dependencyService.addDependency(ticketId, request);
        return ResponseEntity.ok().build();
    }

    // GET /tickets/:ticketId/dependencies - List dependencies
    @GetMapping
    public ResponseEntity<List<Ticket>> getDependencies(@PathVariable Long ticketId) {
        return ResponseEntity.ok(dependencyService.getDependencies(ticketId));
    }

    // DELETE /tickets/:ticketId/dependencies/:blockerId - Remove a dependency
    @DeleteMapping("/{blockerId}")
    public ResponseEntity<Void> removeDependency(
            @PathVariable Long ticketId,
            @PathVariable Long blockerId) {
        dependencyService.removeDependency(ticketId, blockerId);
        return ResponseEntity.ok().build();
    }
}