package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.CommentCreateRequest;
import com.att.tdp.issueflow.dto.CommentUpdateRequest;
import com.att.tdp.issueflow.model.Comment;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.CommentRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    // Regex pattern to find @username
    private static final Pattern MENTION_PATTERN = Pattern.compile("@([a-zA-Z0-9_]+)");

    public List<Comment> getCommentsByTicketId(Long ticketId) {
        return commentRepository.findByTicketId(ticketId);
    }

    public Comment addComment(Long ticketId, CommentCreateRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        User author = userRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new RuntimeException("Author not found"));

        Set<User> mentions = extractMentions(request.getContent());

        Comment comment = Comment.builder()
                .content(request.getContent())
                .ticket(ticket)
                .author(author)
                .mentionedUsers(mentions)
                .build();

        return commentRepository.save(comment);
    }

    public Comment updateComment(Long ticketId, Long commentId, CommentUpdateRequest request) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getTicket().getId().equals(ticketId)) {
            throw new IllegalArgumentException("Comment does not belong to the specified ticket");
        }

        comment.setContent(request.getContent());

        // Re-evaluate mentions on update
        Set<User> updatedMentions = extractMentions(request.getContent());
        comment.setMentionedUsers(updatedMentions);

        // Optimistic Locking (@Version in the Comment entity) prevents two users
        // from editing this at the exact same time
        return commentRepository.save(comment);
    }

    public void deleteComment(Long ticketId, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        if (!comment.getTicket().getId().equals(ticketId)) {
            throw new IllegalArgumentException("Comment does not belong to the specified ticket");
        }

        commentRepository.delete(comment);
    }

    public List<Comment> getMentionsForUser(Long userId) {
        return commentRepository.findByMentionedUsersIdOrderByIdDesc(userId);
    }

    private Set<User> extractMentions(String content) {
        Set<User> mentionedUsers = new HashSet<>();
        if (content == null || content.isEmpty()) {
            return mentionedUsers;
        }

        Matcher matcher = MENTION_PATTERN.matcher(content);
        while (matcher.find()) {
            String username = matcher.group(1); // Extract the username without the '@'

            // Case-insensitive matching as per constraints
            userRepository.findByUsernameIgnoreCase(username)
                    .ifPresent(mentionedUsers::add);
        }
        return mentionedUsers;
    }
}