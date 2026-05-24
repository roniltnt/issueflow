package com.att.tdp.issueflow.dto;

import com.att.tdp.issueflow.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Username cannot be blank")
    private String username;

    @Email(message = "Email should be valid")
    @NotBlank(message = "Email cannot be blank")
    private String email;

    @NotBlank(message = "Password cannot be blank")
    // Added password for registration
    private String password;

    @NotBlank(message = "Full name cannot be blank")
    private String fullName;

    @NotNull(message = "Role must be specified (ADMIN or DEVELOPER)")
    private Role role;
}