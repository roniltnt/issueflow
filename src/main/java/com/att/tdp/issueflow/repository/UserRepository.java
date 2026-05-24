package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.dto.WorkloadResponse;
import com.att.tdp.issueflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data JPA will automatically translate this into:
    // SELECT * FROM users WHERE username = ?
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // For case-insensitive mention matching
    Optional<User> findByUsernameIgnoreCase(String username);

    @Query(
            "SELECT new com.att.tdp.issueflow.dto.WorkloadResponse(u.id, u.username, COUNT(t.id)) " +
                    "FROM User u " +
                    "LEFT JOIN Ticket t ON t.assignee.id = u.id AND t.project.id = :projectId AND t.status != 'DONE' AND t.isDeleted = false " +
                    "WHERE u.role = 'DEVELOPER' " +
                    "GROUP BY u.id, u.username " +
                    "ORDER BY COUNT(t.id) ASC, u.id ASC"
    )
    List<WorkloadResponse> getDeveloperWorkloads(@Param("projectId") Long projectId);
}