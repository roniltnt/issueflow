package com.att.tdp.issueflow.dto;

import com.att.tdp.issueflow.model.Priority;
import com.att.tdp.issueflow.model.Status;
import com.att.tdp.issueflow.model.TicketType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class TicketCreateRequest {

    @NotBlank(message = "Title cannot be blank")
    private String title;

    private String description;

    @NotNull(message = "Status must be provided")
    private Status status;

    @NotNull(message = "Priority must be provided")
    private Priority priority;

    @NotNull(message = "Type must be provided")
    private TicketType type;

    @NotNull(message = "Project ID must be provided")
    private Long projectId;

    // Optional - if null, auto-assignment will trigger
    private Long assigneeId;

    // Optional
    private OffsetDateTime dueDate;
}