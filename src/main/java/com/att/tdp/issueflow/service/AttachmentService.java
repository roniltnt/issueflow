package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.AttachmentResponse;
import com.att.tdp.issueflow.model.Attachment;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.repository.AttachmentRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TicketRepository ticketRepository;

    // The allowed MIME types
    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            "image/png",
            "image/jpeg",
            "application/pdf",
            "text/plain"
    );

    public AttachmentResponse uploadAttachment(Long ticketId, MultipartFile file) throws IOException {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("File type not allowed. Only PNG, JPEG, PDF, and Plain Text are accepted.");
        }

        // Validate file is not empty
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot upload an empty file.");
        }

        // Create and save the attachment entity
        Attachment attachment = Attachment.builder()
                .filename(file.getOriginalFilename())
                .contentType(contentType)
                .data(file.getBytes())
                .ticket(ticket)
                .build();

        Attachment savedAttachment = attachmentRepository.save(attachment);

        // Return the formatted response
        return AttachmentResponse.builder()
                .id(savedAttachment.getId())
                .ticketId(ticket.getId())
                .filename(savedAttachment.getFilename())
                .contentType(savedAttachment.getContentType())
                .build();
    }

    public void deleteAttachment(Long ticketId, Long attachmentId) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new RuntimeException("Attachment not found with id: " + attachmentId));

        // Ensure the attachment actually belongs to the specified ticket
        if (!attachment.getTicket().getId().equals(ticketId)) {
            throw new IllegalArgumentException("Attachment does not belong to the specified ticket.");
        }

        attachmentRepository.delete(attachment);
    }
}