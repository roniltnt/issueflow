package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.CommentCreateRequest;
import com.att.tdp.issueflow.model.Comment;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.CommentRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CommentService commentService;

    private Ticket mockTicket;
    private User author;
    private User mentionedUser1;
    private User mentionedUser2;

    @BeforeEach
    void setUp() {
        mockTicket = Ticket.builder().id(1L).build();
        author = User.builder().id(10L).username("author").build();
        mentionedUser1 = User.builder().id(20L).username("jdoe").build();
        mentionedUser2 = User.builder().id(30L).username("asmith").build();
    }

    @Test
    void addComment_WithMultipleMentions_ShouldExtractAndLinkUsersCorrectly() {
        // Arrange
        CommentCreateRequest request = new CommentCreateRequest();
        request.setAuthorId(10L);
        // Testing tricky regex spacing and cases
        request.setContent("Hey @jdoe, can you and @ASMITH check this? @unknownUser");

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(mockTicket));
        when(userRepository.findById(10L)).thenReturn(Optional.of(author));

        // Mocking the case-insensitive search
        when(userRepository.findByUsernameIgnoreCase("jdoe")).thenReturn(Optional.of(mentionedUser1));
        when(userRepository.findByUsernameIgnoreCase("ASMITH")).thenReturn(Optional.of(mentionedUser2));
        when(userRepository.findByUsernameIgnoreCase("unknownUser")).thenReturn(Optional.empty());

        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Comment createdComment = commentService.addComment(1L, request);

        // Assert
        assertEquals(2, createdComment.getMentionedUsers().size(), "Should only extract users that exist in the DB");
        assertTrue(createdComment.getMentionedUsers().contains(mentionedUser1));
        assertTrue(createdComment.getMentionedUsers().contains(mentionedUser2));
    }
}