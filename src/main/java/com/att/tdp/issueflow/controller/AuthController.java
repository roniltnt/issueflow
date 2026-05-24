package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.AuthResponse;
import com.att.tdp.issueflow.dto.LoginRequest;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.UserRepository;
import com.att.tdp.issueflow.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    // POST /auth/login - Login (obtain JWT)
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // POST /auth/logout - Logout (invalidate token)
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // Stateless JWT architecture
        return ResponseEntity.ok().build();
    }

    // GET /auth/me - Get current user
    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser() {
        // Extract the authenticated username from the Security Context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Ensure we don't return the hashed password in the response
        currentUser.setPassword(null);

        return ResponseEntity.ok(currentUser);
    }
}