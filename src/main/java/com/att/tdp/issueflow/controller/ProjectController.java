package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.ProjectCreateRequest;
import com.att.tdp.issueflow.dto.ProjectUpdateRequest;
import com.att.tdp.issueflow.dto.WorkloadResponse;
import com.att.tdp.issueflow.model.Project;
import com.att.tdp.issueflow.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    // GET /projects - Get all projects
    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    // GET /projects/:projectId - Get project by ID
    @GetMapping("/{projectId}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectById(projectId));
    }

    // POST /projects - Create a project
    @PostMapping
    public ResponseEntity<Project> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        return ResponseEntity.ok(projectService.createProject(request));
    }

    // PATCH /projects/:projectId - Update a project
    @PatchMapping("/{projectId}")
    public ResponseEntity<Project> updateProject(
            @PathVariable Long projectId,
            @RequestBody ProjectUpdateRequest request) {
        return ResponseEntity.ok(projectService.updateProject(projectId, request));
    }

    // DELETE /projects/:projectId - Soft-delete a project
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> softDeleteProject(@PathVariable Long projectId) {
        projectService.softDeleteProject(projectId);
        return ResponseEntity.ok().build();
    }

    // GET /projects/deleted - List soft-deleted projects
    @GetMapping("/deleted")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Project>> getDeletedProjects() {
        return ResponseEntity.ok(projectService.findAllDeleted());
    }

    // POST /projects/:projectId/restore - Restore a soft-deleted project
    @PostMapping("/{projectId}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> restoreProject(@PathVariable Long projectId) {
        projectService.restoreProject(projectId);
        return ResponseEntity.ok().build();
    }

    // GET /projects/:projectId/workload - Get project workload
    @GetMapping("/{projectId}/workload")
    public ResponseEntity<List<WorkloadResponse>> getProjectWorkload(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectWorkload(projectId));
    }
}