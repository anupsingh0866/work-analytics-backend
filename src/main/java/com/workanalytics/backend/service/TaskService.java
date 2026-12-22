package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.task.TaskDtos;
import com.workanalytics.backend.enums.PriorityLevel;
import com.workanalytics.backend.enums.TaskStatus;
import com.workanalytics.backend.enums.TaskType;
import org.springframework.web.multipart.MultipartFile;

public interface TaskService {

    PageResponse<TaskDtos.TaskResponse> getAllTasks(
            Long callerId, boolean isManager,
            Long projectId, Long assignedTo, TaskStatus status,
            TaskType type, PriorityLevel priority, String search,
            int page, int limit);

    TaskDtos.TaskResponse getTaskById(Long id, Long callerId);

    TaskDtos.TaskResponse createTask(TaskDtos.CreateTaskRequest req,
                                     Long callerId, boolean isManager);

    TaskDtos.TaskResponse updateTask(Long id, TaskDtos.UpdateTaskRequest req,
                                     Long callerId, boolean isManager);

    void deleteTask(Long id, Long callerId, boolean isManager);

    TaskDtos.TaskResponse updateTaskStatus(Long id, TaskDtos.UpdateTaskStatusRequest req,
                                           Long callerId, boolean isManager);

    TaskDtos.TaskResponse updateTaskProgress(Long id, TaskDtos.UpdateTaskProgressRequest req,
                                              Long callerId);

    TaskDtos.TaskResponse assignTask(Long id, TaskDtos.AssignTaskRequest req, Long callerId);

    // Subtasks
    TaskDtos.TaskResponse createSubtask(Long parentId, TaskDtos.CreateSubtaskRequest req,
                                         Long callerId, boolean isManager);

    // Comments
    PageResponse<TaskDtos.CommentResponse> getComments(Long taskId, Long callerId,
                                                        int page, int limit);

    TaskDtos.CommentResponse addComment(Long taskId, TaskDtos.CreateCommentRequest req,
                                         Long callerId);

    // Attachments
    TaskDtos.AttachmentResponse uploadAttachment(Long taskId, MultipartFile file, Long callerId);

    void deleteAttachment(Long taskId, Long attachmentId, Long callerId, boolean isManager);

    // Watchers
    void addWatcher(Long taskId, Long userId);
    void removeWatcher(Long taskId, Long userId);
}
