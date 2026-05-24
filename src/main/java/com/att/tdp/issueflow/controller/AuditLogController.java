package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.model.AuditLog;
import com.att.tdp.issueflow.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    // GET /audit-logs - Get audit logs
    @GetMapping
    public ResponseEntity<List<AuditLog>> getAuditLogs(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String actor) {

        Specification<AuditLog> spec = Specification.where(null);

        if (entityType != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("entityType"), entityType));
        if (entityId != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("entityId"), entityId));
        if (action != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("action"), action));
        if (actor != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("actor"), actor));

        return ResponseEntity.ok(auditLogRepository.findAll(spec));
    }
}