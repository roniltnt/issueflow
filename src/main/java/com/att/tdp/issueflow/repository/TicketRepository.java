package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.OffsetDateTime;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Retrieves all tickets for a specific project
    List<Ticket> findByProjectId(Long projectId);

    // Count open tickets (not DONE) for a specific user in a specific project
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignee.id = :userId AND t.project.id = :projectId AND t.status != 'DONE' AND t.isDeleted = false")
    long countOpenTicketsByAssigneeAndProject(@Param("userId") Long userId, @Param("projectId") Long projectId);

    // Finds all active tickets that have passed their due date and are not DONE
    @Query("SELECT t FROM Ticket t WHERE t.dueDate IS NOT NULL AND t.dueDate < :now AND t.status != 'DONE' AND t.isDeleted = false")
    List<Ticket> findOverdueTickets(@Param("now") OffsetDateTime now);

    List<Ticket> findByProjectIdAndIsDeletedTrue(Long projectId);
}