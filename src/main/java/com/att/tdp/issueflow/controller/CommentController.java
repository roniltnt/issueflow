package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.CommentCreateRequest;
import com.att.tdp.issueflow.dto.CommentResponse;
import com.att.tdp.issueflow.dto.CommentUpdateRequest;
import com.att.tdp.issueflow.dto.UserResponse;
import com.att.tdp.issueflow.model.Comment;
import com.att.tdp.issueflow.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tickets/{ticketId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // GET /tickets/:ticketId/comments - Get comments for ticket
    @GetMapping
    public ResponseEntity<List<CommentResponse>> getCommentsForTicket(@PathVariable Long ticketId) {
        List<CommentResponse> responses = commentService.getCommentsByTicketId(ticketId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    // POST /tickets/:ticketId/comments - Add a comment
    @PostMapping
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long ticketId,
            @Valid @RequestBody CommentCreateRequest request) {
        Comment comment = commentService.addComment(ticketId, request);
        return ResponseEntity.ok(mapToResponse(comment));
    }

    // PATCH /tickets/:ticketId/comments/:commentId - Update a comment
    @PatchMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable Long ticketId,
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest request) {
        Comment comment = commentService.updateComment(ticketId, commentId, request);
        return ResponseEntity.ok(mapToResponse(comment));
    }

    // DELETE /tickets/:ticketId/comments/:commentId - Delete a comment
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long ticketId,
            @PathVariable Long commentId) {
        commentService.deleteComment(ticketId, commentId);
        return ResponseEntity.ok().build();
    }

    private CommentResponse mapToResponse(Comment comment) {
        List<UserResponse> mentioned = comment.getMentionedUsers() != null ?
                comment.getMentionedUsers().stream()
                        .map(u -> new UserResponse(u.getId(), u.getUsername(), u.getFullName()))
                        .collect(Collectors.toList()) : List.of();

        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorId(comment.getAuthor() != null ? comment.getAuthor().getId() : null)
                .mentionedUsers(mentioned)
                .build();
    }
}