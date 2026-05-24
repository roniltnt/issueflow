package com.att.tdp.issueflow.dto;

import com.att.tdp.issueflow.model.Role;
import lombok.Data;

@Data
public class UpdateUserRequest {
    // Only fullName and role can be updated
    private String fullName;
    private Role role;
}