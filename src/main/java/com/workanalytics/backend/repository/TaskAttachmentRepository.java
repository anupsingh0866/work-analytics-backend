package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.TaskAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskAttachmentRepository extends JpaRepository<TaskAttachment, Long> {

    // All attachments for a task (task detail screen)
    List<TaskAttachment> findByTaskIdOrderByCreatedAtDesc(Long taskId);

    // Verify ownership before delete
    Optional<TaskAttachment> findByIdAndTaskId(Long id, Long taskId);

    // Count for task detail badge
    long countByTaskId(Long taskId);

    // All attachments uploaded by a user (for user profile / data export)
    List<TaskAttachment> findByUploadedByIdOrderByCreatedAtDesc(Long uploadedById);
}
