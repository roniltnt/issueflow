package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.*;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.UserRepository;
import com.att.tdp.issueflow.service.AuthService;
import com.att.tdp.issueflow.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final CommentService commentService;

    // POST /users - Create a user (Registration)
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody RegisterRequest request) {
        User createdUser = authService.register(request);
        // Ensure we don't return the hashed password in the response
        createdUser.setPassword(null);
        return ResponseEntity.ok(createdUser);
    }

    // GET /users - Get all users
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll().stream()
                .peek(user -> user.setPassword(null)) // Hide passwords
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // GET /users/:userId - Get user by ID
    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        user.setPassword(null); // Hide password
        return ResponseEntity.ok(user);
    }

    // POST /users/update/:userId - Update a user (As per API table)
    @PostMapping("/update/{userId}")
    public ResponseEntity<User> updateUser(@PathVariable Long userId, @RequestBody UpdateUserRequest request) {
        User userToUpdate = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Update allowed fields
        if (request.getFullName() != null) {
            userToUpdate.setFullName(request.getFullName());
        }
        if (request.getRole() != null) {
            userToUpdate.setRole(request.getRole());
        }

        User updatedUser = userRepository.save(userToUpdate);
        updatedUser.setPassword(null); // Hide password
        return ResponseEntity.ok(updatedUser);
    }

    // DELETE /users/:userId - Delete a user
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found with id: " + userId);
        }
        userRepository.deleteById(userId);
        return ResponseEntity.ok().build();
    }

    // GET /users/:userId/mentions - Get mentions for a user
    @GetMapping("/{userId}/mentions")
    public ResponseEntity<PagedResponse<CommentResponse>> getUserMentions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        List<CommentResponse> responses = commentService.getMentionsForUser(userId).stream()
                .map(comment -> {
                    List<UserResponse> mentioned = comment.getMentionedUsers().stream()
                            .map(u -> new UserResponse(u.getId(), u.getUsername(), u.getFullName()))
                            .toList();
                    return CommentResponse.builder()
                            .id(comment.getId())
                            .content(comment.getContent())
                            .authorId(comment.getAuthor() != null ? comment.getAuthor().getId() : null)
                            .mentionedUsers(mentioned)
                            .build();
                }).toList();

        PagedResponse<com.att.tdp.issueflow.dto.CommentResponse> pagedResponse =
                new PagedResponse<>(responses, responses.size(), page);

        return ResponseEntity.ok(pagedResponse);
    }
}