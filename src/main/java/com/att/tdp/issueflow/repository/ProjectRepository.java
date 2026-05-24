package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    // Basic CRUD operations are inherited automatically
    // The @SQLRestriction("is_deleted = false") on the Project entity
    // ensures soft-deleted projects are filtered out by default

    List<Project> findByIsDeletedTrue();
}