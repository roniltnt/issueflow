package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.TicketCreateRequest;
import com.att.tdp.issueflow.dto.TicketUpdateRequest;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.service.TicketService;
import com.att.tdp.issueflow.service.CsvService;
import com.att.tdp.issueflow.dto.ImportSummaryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;
    private final CsvService csvService;

    // GET /tickets?projectId=:projectId - Get tickets by project
    @GetMapping
    public ResponseEntity<List<Ticket>> getTicketsByProject(@RequestParam Long projectId) {
        return ResponseEntity.ok(ticketService.getTicketsByProject(projectId));
    }

    // GET /tickets/:ticketId - Get ticket by ID
    @GetMapping("/{ticketId}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ticketService.getTicketById(ticketId));
    }

    // POST /tickets - Create a ticket
    @PostMapping
    public ResponseEntity<Ticket> createTicket(@Valid @RequestBody TicketCreateRequest request) {
        return ResponseEntity.ok(ticketService.createTicket(request));
    }

    // PATCH /tickets/:ticketId - Update a ticket
    @PatchMapping("/{ticketId}")
    public ResponseEntity<Ticket> updateTicket(
            @PathVariable Long ticketId,
            @RequestBody TicketUpdateRequest request) {
        return ResponseEntity.ok(ticketService.updateTicket(ticketId, request));
    }

    // DELETE /tickets/:ticketId - Soft-delete a ticket
    @DeleteMapping("/{ticketId}")
    public ResponseEntity<Void> softDeleteTicket(@PathVariable Long ticketId) {
        ticketService.softDeleteTicket(ticketId);
        return ResponseEntity.ok().build();
    }

    // GET /tickets/export?projectId=:projectId - Export tickets to CSV
    @GetMapping("/export")
    public ResponseEntity<Resource> exportTickets(@RequestParam Long projectId) {
        String filename = "tickets_project_" + projectId + ".csv";
        InputStreamResource file = new InputStreamResource(csvService.exportTickets(projectId));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(file);
    }

    // POST /tickets/import - Import tickets from CSV
    @PostMapping("/import")
    public ResponseEntity<ImportSummaryResponse> importTickets(
            @RequestParam("file") MultipartFile file,
            @RequestParam("projectId") Long projectId) {

        return ResponseEntity.ok(csvService.importTickets(projectId, file));
    }

    // GET /tickets/deleted?projectId=:projectId - List soft-deleted tickets
    @GetMapping("/deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Ticket>> getDeletedTickets(@RequestParam Long projectId) {
        return ResponseEntity.ok(ticketService.getDeletedTickets(projectId));
    }

    // POST /tickets/:ticketId/restore - Restore a soft-deleted ticket
    @PostMapping("/{ticketId}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> restoreTicket(@PathVariable Long ticketId) {
        ticketService.restoreTicket(ticketId);
        return ResponseEntity.ok().build();
    }
}