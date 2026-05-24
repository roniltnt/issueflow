package com.att.tdp.issueflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentUpdateRequest {

    @NotBlank(message = "Content cannot be blank")
    private String content;
}