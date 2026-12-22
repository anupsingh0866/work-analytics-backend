package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.TaskComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TaskCommentRepository extends JpaRepository<TaskComment, Long> {

    Optional<TaskComment> findByIdAndDeletedAtIsNull(Long id);

    // GET /tasks/{taskId}/comments — top-level comments only, paginated
    // Replies are fetched via the replies collection on each comment
    @Query("""
        SELECT c FROM TaskComment c
        WHERE c.task.id = :taskId
          AND c.parentComment IS NULL
          AND c.deletedAt IS NULL
        ORDER BY c.createdAt ASC
    """)
    Page<TaskComment> findTopLevelByTaskId(@Param("taskId") Long taskId, Pageable pageable);

    // Count for task detail badge (includes soft-deleted as "deleted comment" placeholders)
    @Query("SELECT COUNT(c) FROM TaskComment c WHERE c.task.id = :taskId AND c.parentComment IS NULL")
    long countTopLevelByTaskId(@Param("taskId") Long taskId);

    // Soft delete a comment (keep as placeholder for nested replies)
    @Modifying
    @Query("UPDATE TaskComment c SET c.deletedAt = :now WHERE c.id = :id")
    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);
}
