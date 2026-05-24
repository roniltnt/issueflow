package com.att.tdp.issueflow.dto;

import lombok.Data;

@Data
public class ProjectUpdateRequest {
    // Both fields are optional during an update
    private String name;
    private String description;
}