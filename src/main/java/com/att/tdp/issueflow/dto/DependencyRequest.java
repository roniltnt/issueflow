package com.att.tdp.issueflow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DependencyRequest {

    @NotNull(message = "Blocked by ID cannot be null")
    private Long blockedBy;
}