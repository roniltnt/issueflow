package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // Retrieves all comments belonging to a specific ticket
    List<Comment> findByTicketId(Long ticketId);

    // Retrieves all comments where a specific user is mentioned
    @Query("SELECT c FROM Comment c JOIN c.mentionedUsers m WHERE m.id = :userId ORDER BY c.id DESC")
    Page<Comment> findByMentionedUserId(@Param("userId") Long userId, Pageable pageable);

    List<Comment> findByMentionedUsersIdOrderByIdDesc(Long userId);
}