package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.ProjectCreateRequest;
import com.att.tdp.issueflow.dto.ProjectUpdateRequest;
import com.att.tdp.issueflow.dto.WorkloadResponse;
import com.att.tdp.issueflow.model.Project;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.ProjectRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public List<Project> getAllProjects() {
        // The @SQLRestriction("is_deleted = false") on the Project entity
        // automatically filters out soft-deleted projects
        return projectRepository.findAll();
    }

    public Project getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found with id: " + projectId));
    }

    public Project createProject(ProjectCreateRequest request) {
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner not found with id: " + request.getOwnerId()));

        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .isDeleted(false)
                .build();

        return projectRepository.save(project);
    }

    public Project updateProject(Long projectId, ProjectUpdateRequest request) {
        Project project = getProjectById(projectId);

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            project.setName(request.getName());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }

        return projectRepository.save(project);
    }

    public void softDeleteProject(Long projectId) {
        Project project = getProjectById(projectId);

        project.setDeleted(true);
        projectRepository.save(project);
    }

    public List<Project> findAllDeleted() {
        return projectRepository.findByIsDeletedTrue();
    }

    public void restoreProject(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Project not found"));
        project.setDeleted(false);
        projectRepository.save(project);
    }

    public List<WorkloadResponse> getProjectWorkload(Long projectId) {
        return userRepository.getDeveloperWorkloads(projectId);
    }
}