package com.att.tdp.issueflow.dto;

import com.att.tdp.issueflow.model.Priority;
import com.att.tdp.issueflow.model.Status;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class TicketUpdateRequest {
    private String title;
    private String description;
    private Status status;
    private Priority priority;
    private Long assigneeId;
    private OffsetDateTime dueDate;
}