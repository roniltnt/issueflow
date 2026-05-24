package com.att.tdp.issueflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentCreateRequest {

    @NotNull(message = "Author ID must be provided")
    private Long authorId;

    @NotBlank(message = "Content cannot be blank")
    private String content;
}