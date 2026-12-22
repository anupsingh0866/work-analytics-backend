package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.TaskWatcher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskWatcherRepository extends JpaRepository<TaskWatcher, Long> {

    boolean existsByTaskIdAndUserId(Long taskId, Long userId);

    Optional<TaskWatcher> findByTaskIdAndUserId(Long taskId, Long userId);

    void deleteByTaskIdAndUserId(Long taskId, Long userId);

    // All watcher user IDs for a task — used when firing notifications
    @Query("SELECT tw.user.id FROM TaskWatcher tw WHERE tw.task.id = :taskId")
    List<Long> findWatcherUserIdsByTaskId(@Param("taskId") Long taskId);

    // Count watchers for task detail display
    long countByTaskId(Long taskId);
}
