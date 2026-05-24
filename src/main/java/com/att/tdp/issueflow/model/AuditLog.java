package com.att.tdp.issueflow.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    // CREATE, UPDATE, DELETE, AUTO_ASSIGN, ESCALATE
    private String action;

    @Column(name = "entity_type", nullable = false)
    // PROJECT, TICKET, COMMENT, USER
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "performed_by")
    // The user ID who performed the action, or null if SYSTEM
    private Long performedBy;

    @Column(nullable = false)
    // USER or SYSTEM
    private String actor;

    @Column(nullable = false)
    private OffsetDateTime timestamp;

    @Column(columnDefinition = "TEXT")
    // Optional extra context
    private String details;
}