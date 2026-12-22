////package com.workanalytics.backend.service.impl;
////
////import com.workanalytics.backend.dto.common.PageResponse;
////import com.workanalytics.backend.dto.task.TaskDtos;
////import com.workanalytics.backend.entity.*;
////import com.workanalytics.backend.enums.*;
////import com.workanalytics.backend.exception.*;
////import com.workanalytics.backend.repository.*;
////import com.workanalytics.backend.service.*;
////import lombok.RequiredArgsConstructor;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.data.domain.*;
////import org.springframework.stereotype.Service;
////import org.springframework.transaction.annotation.Transactional;
////import org.springframework.web.multipart.MultipartFile;
////
////import java.math.BigDecimal;
////import java.time.LocalDateTime;
////import java.util.*;
////
////@Slf4j
////@Service
////@RequiredArgsConstructor
////public class TaskServiceImpl implements TaskService {
////
////    private final TaskRepository            taskRepository;
////    private final TaskCommentRepository     taskCommentRepository;
////    private final TaskAttachmentRepository  taskAttachmentRepository;
////    private final TaskWatcherRepository     taskWatcherRepository;
////    private final ProjectRepository         projectRepository;
////    private final ProjectMemberRepository   projectMemberRepository;
////    private final UserRepository            userRepository;
////    private final TagRepository             tagRepository;
////    private final ActivityLogRepository     activityLogRepository;
////    private final NotificationService       notificationService;
////    private final AchievementService        achievementService;
////
////    // ── Listing ───────────────────────────────────────────────────────────────
////
////    @Override
////    @Transactional(readOnly = true)
////    public PageResponse<TaskDtos.TaskResponse> getAllTasks(
////            Long callerId, boolean isManager,
////            Long projectId, Long assignedTo, TaskStatus status,
////            TaskType type, PriorityLevel priority, String search,
////            int page, int limit) {
////
////        // Employees can only see their own tasks unless filtering by project
////        Long filterAssignedTo = isManager ? assignedTo : callerId;
////
////        Pageable pageable = PageRequest.of(page - 1, limit);
////        Page<Task> result = taskRepository.findAllFiltered(
////                projectId, filterAssignedTo, status, type, priority, search, pageable);
////
////        return PageResponse.of(result.map(this::toResponse));
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public TaskDtos.TaskResponse getTaskById(Long id, Long callerId) {
////        Task task = findActiveTask(id);
////        assertTaskAccess(task, callerId);
////        return toResponse(task);
////    }
////
////    // ── CRUD ─────────────────────────────────────────────────────────────────
////
////    @Override
////    @Transactional
////    public TaskDtos.TaskResponse createTask(TaskDtos.CreateTaskRequest req,
////                                            Long callerId, boolean isManager) {
////        Project project = projectRepository.findByIdAndDeletedAtIsNull(req.getProjectId())
////                .orElseThrow(() -> new ResourceNotFoundException("Project", req.getProjectId()));
////
////        // Assert caller is a member of the project
////        if (!projectMemberRepository.existsByProjectIdAndUserId(project.getId(), callerId)) {
////            throw new ForbiddenException("You are not a member of this project");
////        }
////
////        User assignedBy = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
////
////        // Employees can only assign to themselves
////        Long assignToId = req.getAssignedTo();
////        if (!isManager) {
////            assignToId = callerId;
////        }
////
////        // Lambda requires effectively final — copy after all reassignments are done
////        final Long finalAssignToId = assignToId;
////
////        User assignedTo = null;
////        if (finalAssignToId != null) {
////            assignedTo = userRepository.findByIdAndDeletedAtIsNull(finalAssignToId)
////                    .orElseThrow(() -> new ResourceNotFoundException("User", finalAssignToId));
////            // Verify assignee is a project member
////            if (!projectMemberRepository.existsByProjectIdAndUserId(project.getId(), finalAssignToId)) {
////                throw new BadRequestException("Assignee is not a member of this project");
////            }
////        }
////
////        Task task = Task.builder()
////                .title(req.getTitle())
////                .description(req.getDescription())
////                .type(req.getType() != null ? req.getType() : TaskType.TASK)
////                .status(req.getStatus() != null ? req.getStatus() : TaskStatus.TO_DO)
////                .priority(req.getPriority())
////                .project(project)
////                .assignedTo(assignedTo)
////                .assignedBy(assignedBy)
////                .estimatedHours(req.getEstimatedHours())
////                .progress(req.getProgress() != null ? req.getProgress() : BigDecimal.ZERO)
////                .startDate(req.getStartDate())
////                .dueDate(req.getDueDate())
////                .storyPoints(req.getStoryPoints())
////                .isBlocked(false)
////                .orderIndex(0)
////                .build();
////
////        taskRepository.save(task);
////        saveTags(task, req.getTags());
////
////        // Notify assignee
////        if (assignedTo != null && !assignedTo.getId().equals(callerId)) {
////            notificationService.send(
////                    assignedTo.getId(),
////                    NotificationType.TASK_ASSIGNED,
////                    "New task assigned",
////                    assignedBy.getName() + " assigned you: " + task.getTitle(),
////                    Map.of("taskId", task.getId(), "projectId", project.getId()));
////        }
////
////        logActivity(callerId, "TASK_CREATED", "TASK", task.getId(),
////                Map.of("title", task.getTitle()));
////
////        return toResponse(task);
////    }
////
////    @Override
////    @Transactional
////    public TaskDtos.TaskResponse updateTask(Long id, TaskDtos.UpdateTaskRequest req,
////                                            Long callerId, boolean isManager) {
////        Task task = findActiveTask(id);
////        assertTaskAccess(task, callerId);
////
////        Map<String, Object> changes = new HashMap<>();
////
////        if (req.getTitle()       != null) { changes.put("title", task.getTitle()); task.setTitle(req.getTitle()); }
////        if (req.getDescription() != null) task.setDescription(req.getDescription());
////        if (req.getType()        != null) task.setType(req.getType());
////        if (req.getPriority()    != null) { changes.put("priority", task.getPriority()); task.setPriority(req.getPriority()); }
////        if (req.getStartDate()   != null) task.setStartDate(req.getStartDate());
////        if (req.getDueDate()     != null) task.setDueDate(req.getDueDate());
////        if (req.getEstimatedHours() != null) task.setEstimatedHours(req.getEstimatedHours());
////        if (req.getStoryPoints() != null) task.setStoryPoints(req.getStoryPoints());
////        if (req.getIsBlocked()   != null) task.setIsBlocked(req.getIsBlocked());
////        if (req.getBlockedReason()!= null) task.setBlockedReason(req.getBlockedReason());
////        if (req.getOrderIndex()  != null) task.setOrderIndex(req.getOrderIndex());
////
////        if (req.getProgress() != null) {
////            changes.put("progress", task.getProgress());
////            task.setProgress(req.getProgress());
////        }
////
////        // Status change
////        if (req.getStatus() != null && req.getStatus() != task.getStatus()) {
////            changes.put("statusFrom", task.getStatus());
////            changes.put("statusTo",   req.getStatus());
////            task.setStatus(req.getStatus());
////            handleStatusChange(task, req.getStatus(), callerId);
////        }
////
////        // Reassignment — manager only
////        if (req.getAssignedTo() != null && isManager) {
////            User newAssignee = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
////                    .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));
////            task.setAssignedTo(newAssignee);
////            notifyTaskUpdate(task, newAssignee.getId(), callerId);
////        }
////
////        if (req.getTags() != null) saveTags(task, req.getTags());
////
////        taskRepository.save(task);
////        notifyWatchers(task, callerId, NotificationType.TASK_UPDATED, task.getTitle() + " was updated");
////        logActivity(callerId, "TASK_UPDATED", "TASK", task.getId(), changes);
////
////        return toResponse(task);
////    }
////
////    @Override
////    @Transactional
////    public void deleteTask(Long id, Long callerId, boolean isManager) {
////        Task task = findActiveTask(id);
////        if (!isManager && !callerId.equals(task.getAssignedBy().getId())) {
////            throw new ForbiddenException("Only the task creator or a manager can delete this task");
////        }
////        taskRepository.softDeleteSubtasksByParentId(id, LocalDateTime.now());
////        taskRepository.softDeleteById(id, LocalDateTime.now());
////        logActivity(callerId, "TASK_DELETED", "TASK", id, Map.of("title", task.getTitle()));
////    }
////
////    // ── Status / Progress / Assignment ────────────────────────────────────────
////
////    @Override
////    @Transactional
////    public TaskDtos.TaskResponse updateTaskStatus(Long id, TaskDtos.UpdateTaskStatusRequest req,
////                                                  Long callerId, boolean isManager) {
////        Task task = findActiveTask(id);
////        assertTaskAccess(task, callerId);
////
////        TaskStatus oldStatus = task.getStatus();
////        task.setStatus(req.getStatus());
////        handleStatusChange(task, req.getStatus(), callerId);
////        taskRepository.save(task);
////
////        notifyWatchers(task, callerId, NotificationType.TASK_UPDATED,
////                task.getTitle() + " status changed to " + req.getStatus());
////        logActivity(callerId, "STATUS_CHANGED", "TASK", id,
////                Map.of("from", oldStatus, "to", req.getStatus()));
////
////        return toResponse(task);
////    }
////
////    @Override
////    @Transactional
////    public TaskDtos.TaskResponse updateTaskProgress(Long id, TaskDtos.UpdateTaskProgressRequest req,
////                                                    Long callerId) {
////        Task task = findActiveTask(id);
////        assertTaskAccess(task, callerId);
////        task.setProgress(req.getProgress());
////
////        // Auto-complete if progress hits 100
////        if (req.getProgress().compareTo(new BigDecimal("100")) >= 0
////                && task.getStatus() != TaskStatus.DONE) {
////            task.setStatus(TaskStatus.DONE);
////            handleStatusChange(task, TaskStatus.DONE, callerId);
////        }
////
////        taskRepository.save(task);
////        logActivity(callerId, "PROGRESS_UPDATED", "TASK", id,
////                Map.of("progress", req.getProgress()));
////
////        return toResponse(task);
////    }
////
////    @Override
////    @Transactional
////    public TaskDtos.TaskResponse assignTask(Long id, TaskDtos.AssignTaskRequest req, Long callerId) {
////        Task task = findActiveTask(id);
////        User newAssignee = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
////                .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));
////
////        if (!projectMemberRepository.existsByProjectIdAndUserId(
////                task.getProject().getId(), req.getAssignedTo())) {
////            throw new BadRequestException("User is not a member of the project");
////        }
////
////        task.setAssignedTo(newAssignee);
////        taskRepository.save(task);
////
////        notifyTaskUpdate(task, newAssignee.getId(), callerId);
////        logActivity(callerId, "TASK_ASSIGNED", "TASK", id,
////                Map.of("assignedTo", req.getAssignedTo()));
////
////        return toResponse(task);
////    }
////
////    // ── Subtasks ──────────────────────────────────────────────────────────────
////
////    @Override
////    @Transactional
////    public TaskDtos.TaskResponse createSubtask(Long parentId, TaskDtos.CreateSubtaskRequest req,
////                                               Long callerId, boolean isManager) {
////        Task parent = findActiveTask(parentId);
////        User assignedBy = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
////
////        User assignedTo = null;
////        if (req.getAssignedTo() != null) {
////            assignedTo = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
////                    .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));
////        }
////
////        Task subtask = Task.builder()
////                .title(req.getTitle())
////                .description(req.getDescription())
////                .type(TaskType.SUB_TASK)
////                .status(TaskStatus.TO_DO)
////                .priority(req.getPriority() != null ? req.getPriority() : PriorityLevel.MEDIUM)
////                .project(parent.getProject())
////                .parentTask(parent)
////                .assignedTo(assignedTo)
////                .assignedBy(assignedBy)
////                .estimatedHours(req.getEstimatedHours())
////                .dueDate(req.getDueDate())
////                .progress(BigDecimal.ZERO)
////                .isBlocked(false)
////                .orderIndex(0)
////                .build();
////
////        taskRepository.save(subtask);
////        return toResponse(subtask);
////    }
////
////    // ── Comments ──────────────────────────────────────────────────────────────
////
////    @Override
////    @Transactional(readOnly = true)
////    public PageResponse<TaskDtos.CommentResponse> getComments(Long taskId, Long callerId,
////                                                              int page, int limit) {
////        findActiveTask(taskId); // existence check
////        Pageable pageable = PageRequest.of(page - 1, limit);
////        var pageResult = taskCommentRepository.findTopLevelByTaskId(taskId, pageable);
////        return PageResponse.of(pageResult.map(this::toCommentResponse));
////    }
////
////    @Override
////    @Transactional
////    public TaskDtos.CommentResponse addComment(Long taskId, TaskDtos.CreateCommentRequest req,
////                                               Long callerId) {
////        Task task = findActiveTask(taskId);
////        User user = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
////
////        TaskComment parent = null;
////        if (req.getParentCommentId() != null) {
////            parent = taskCommentRepository.findByIdAndDeletedAtIsNull(req.getParentCommentId())
////                    .orElseThrow(() -> new ResourceNotFoundException(
////                            "Comment", req.getParentCommentId()));
////        }
////
////        TaskComment comment = TaskComment.builder()
////                .task(task)
////                .user(user)
////                .parentComment(parent)
////                .comment(req.getComment())
////                .mentions(req.getMentions() != null ? req.getMentions() : List.of())
////                .isEdited(false)
////                .build();
////
////        taskCommentRepository.save(comment);
////
////        // Notify mentioned users
////        if (req.getMentions() != null) {
////            req.getMentions().forEach(mentionedId ->
////                    notificationService.send(
////                            (long) mentionedId,
////                            NotificationType.MENTION,
////                            "You were mentioned",
////                            user.getName() + " mentioned you in: " + task.getTitle(),
////                            Map.of("taskId", taskId, "commentId", comment.getId())));
////        }
////
////        // Notify task watchers (excluding commenter)
////        notifyWatchers(task, callerId, NotificationType.COMMENT_ADDED,
////                user.getName() + " commented on " + task.getTitle());
////
////        logActivity(callerId, "COMMENT_ADDED", "TASK", taskId,
////                Map.of("commentId", comment.getId()));
////
////        return toCommentResponse(comment);
////    }
////
////    // ── Attachments ───────────────────────────────────────────────────────────
////
////    @Override
////    @Transactional
////    public TaskDtos.AttachmentResponse uploadAttachment(Long taskId, MultipartFile file,
////                                                        Long callerId) {
////        Task task = findActiveTask(taskId);
////        User uploader = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
////
////        // TODO: integrate S3/Azure storage service for actual file upload
////        // For now storing filename as URL placeholder
////        String fileUrl = "/uploads/tasks/" + taskId + "/" + file.getOriginalFilename();
////
////        TaskAttachment attachment = TaskAttachment.builder()
////                .task(task)
////                .uploadedBy(uploader)
////                .fileName(file.getOriginalFilename())
////                .fileUrl(fileUrl)
////                .fileSize(file.getSize())
////                .fileType(file.getContentType())
////                .build();
////
////        taskAttachmentRepository.save(attachment);
////        logActivity(callerId, "ATTACHMENT_UPLOADED", "TASK", taskId,
////                Map.of("fileName", file.getOriginalFilename()));
////
////        return toAttachmentResponse(attachment);
////    }
////
////    @Override
////    @Transactional
////    public void deleteAttachment(Long taskId, Long attachmentId, Long callerId, boolean isManager) {
////        TaskAttachment attachment = taskAttachmentRepository.findByIdAndTaskId(attachmentId, taskId)
////                .orElseThrow(() -> new ResourceNotFoundException("Attachment", attachmentId));
////
////        if (!isManager && !attachment.getUploadedBy().getId().equals(callerId)) {
////            throw new ForbiddenException("Only the uploader or a manager can delete attachments");
////        }
////
////        taskAttachmentRepository.delete(attachment);
////        logActivity(callerId, "ATTACHMENT_DELETED", "TASK", taskId,
////                Map.of("fileName", attachment.getFileName()));
////    }
////
////    // ── Watchers ──────────────────────────────────────────────────────────────
////
////    @Override
////    @Transactional
////    public void addWatcher(Long taskId, Long userId) {
////        if (taskWatcherRepository.existsByTaskIdAndUserId(taskId, userId)) return;
////        Task task = findActiveTask(taskId);
////        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElseThrow();
////        TaskWatcher watcher = TaskWatcher.builder().task(task).user(user).build();
////        taskWatcherRepository.save(watcher);
////    }
////
////    @Override
////    @Transactional
////    public void removeWatcher(Long taskId, Long userId) {
////        taskWatcherRepository.deleteByTaskIdAndUserId(taskId, userId);
////    }
////
////    // ── Private helpers ───────────────────────────────────────────────────────
////
////    private Task findActiveTask(Long id) {
////        return taskRepository.findByIdAndDeletedAtIsNull(id)
////                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
////    }
////
////    private void assertTaskAccess(Task task, Long callerId) {
////        boolean isAssignee  = task.getAssignedTo() != null
////                && task.getAssignedTo().getId().equals(callerId);
////        boolean isAssigner  = task.getAssignedBy().getId().equals(callerId);
////        boolean isMember    = projectMemberRepository
////                .existsByProjectIdAndUserId(task.getProject().getId(), callerId);
////        if (!isAssignee && !isAssigner && !isMember) {
////            throw new ForbiddenException("You do not have access to this task");
////        }
////    }
////
////    private void handleStatusChange(Task task, TaskStatus newStatus, Long callerId) {
////        if (newStatus == TaskStatus.DONE) {
////            task.setProgress(new BigDecimal("100"));
////            // Trigger XP and achievement evaluation
////            if (task.getAssignedTo() != null) {
////                achievementService.onTaskCompleted(task.getAssignedTo().getId(), task.getId());
////            }
////            // Notify task watchers
////            notifyWatchers(task, callerId, NotificationType.TASK_COMPLETED,
////                    task.getTitle() + " has been completed");
////        }
////    }
////
////    private void notifyWatchers(Task task, Long excludeUserId,
////                                NotificationType type, String... messageArgs) {
////        // Build simple notification type TASK_UPDATED / TASK_COMPLETED / COMMENT_ADDED
////        String message = messageArgs.length > 0 ? messageArgs[0] : task.getTitle();
////        taskWatcherRepository.findWatcherUserIdsByTaskId(task.getId())
////                .stream()
////                .filter(uid -> !uid.equals(excludeUserId))
////                .forEach(uid -> notificationService.send(
////                        uid, type, "Task update", message,
////                        Map.of("taskId", task.getId(),
////                                "projectId", task.getProject().getId())));
////    }
////
////    private void notifyTaskUpdate(Task task, Long assigneeId, Long callerId) {
////        User assigner = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
////        notificationService.send(
////                assigneeId,
////                NotificationType.TASK_ASSIGNED,
////                "Task assigned",
////                assigner.getName() + " assigned you: " + task.getTitle(),
////                Map.of("taskId", task.getId(), "projectId", task.getProject().getId()));
////    }
////
////    private void logActivity(Long userId, String action, String entityType,
////                             Long entityId, Map<String, Object> details) {
////        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);
////        if (user == null) return;
////        ActivityLog log = ActivityLog.builder()
////                .user(user)
////                .action(action)
////                .entityType(entityType)
////                .entityId(entityId)
////                .details(details)
////                .build();
////        activityLogRepository.save(log);
////    }
////
////    private void saveTags(Task task, List<String> tagNames) {
////        if (tagNames == null) return;
////        task.getTags().clear();
////        for (String name : tagNames) {
////            String normalized = name.trim().toLowerCase();
////            Tag tag = tagRepository.findByNameIgnoreCase(normalized)
////                    .orElseGet(() -> tagRepository.save(
////                            Tag.builder().name(normalized).build()));
////            task.getTags().add(tag);
////        }
////    }
////
////    // ── Mapping ───────────────────────────────────────────────────────────────
////
////    private TaskDtos.TaskResponse toResponse(Task task) {
////        List<TaskDtos.SubtaskResponse> subtasks = task.getSubtasks()
////                .stream()
////                .filter(s -> s.getDeletedAt() == null)
////                .map(s -> TaskDtos.SubtaskResponse.builder()
////                        .id(s.getId())
////                        .title(s.getTitle())
////                        .status(s.getStatus())
////                        .priority(s.getPriority())
////                        .progress(s.getProgress())
////                        .assignedTo(s.getAssignedTo() != null
////                                ? toUserRef(s.getAssignedTo()) : null)
////                        .dueDate(s.getDueDate())
////                        .build())
////                .toList();
////
////        List<String> tags = task.getTags().stream().map(Tag::getName).toList();
////        List<Long>   watcherIds = taskWatcherRepository.findWatcherUserIdsByTaskId(task.getId());
////        List<TaskDtos.AttachmentResponse> attachments =
////                taskAttachmentRepository.findByTaskIdOrderByCreatedAtDesc(task.getId())
////                        .stream().map(this::toAttachmentResponse).toList();
////
////        long commentCount    = taskCommentRepository.countTopLevelByTaskId(task.getId());
////        long attachmentCount = taskAttachmentRepository.countByTaskId(task.getId());
////
////        return TaskDtos.TaskResponse.builder()
////                .id(task.getId())
////                .title(task.getTitle())
////                .description(task.getDescription())
////                .type(task.getType())
////                .status(task.getStatus())
////                .priority(task.getPriority())
////                .projectId(task.getProject().getId())
////                .projectName(task.getProject().getName())
////                .parentTaskId(task.getParentTask() != null ? task.getParentTask().getId() : null)
////                .subtasks(subtasks)
////                .assignedTo(task.getAssignedTo() != null ? toUserRef(task.getAssignedTo()) : null)
////                .assignedBy(toUserRef(task.getAssignedBy()))
////                .estimatedHours(task.getEstimatedHours())
////                .loggedHours(task.getLoggedHours())
////                .progress(task.getProgress())
////                .startDate(task.getStartDate())
////                .dueDate(task.getDueDate())
////                .completedDate(task.getCompletedDate())
////                .storyPoints(task.getStoryPoints())
////                .sprintId(task.getSprintId())
////                .isBlocked(task.getIsBlocked())
////                .blockedReason(task.getBlockedReason())
////                .tags(tags)
////                .commentCount((int) commentCount)
////                .attachmentCount((int) attachmentCount)
////                .watcherIds(watcherIds)
////                .attachments(attachments)
////                .orderIndex(task.getOrderIndex())
////                .createdAt(task.getCreatedAt())
////                .updatedAt(task.getUpdatedAt())
////                .build();
////    }
////
////    private TaskDtos.UserRef toUserRef(User user) {
////        return TaskDtos.UserRef.builder()
////                .id(user.getId())
////                .name(user.getName())
////                .avatar(user.getAvatar())
////                .build();
////    }
////
////    private TaskDtos.CommentResponse toCommentResponse(TaskComment c) {
////        List<TaskDtos.CommentResponse> replies = c.getReplies()
////                .stream()
////                .filter(r -> r.getDeletedAt() == null)
////                .map(this::toCommentResponse)
////                .toList();
////
////        return TaskDtos.CommentResponse.builder()
////                .id(c.getId())
////                .taskId(c.getTask().getId())
////                .user(toUserRef(c.getUser()))
////                .parentCommentId(c.getParentComment() != null
////                        ? c.getParentComment().getId() : null)
////                .comment(c.isDeleted() ? "[deleted]" : c.getComment())
////                .mentions(c.getMentions())
////                .isEdited(c.getIsEdited())
////                .replies(replies)
////                .createdAt(c.getCreatedAt())
////                .updatedAt(c.getUpdatedAt())
////                .deleted(c.isDeleted())
////                .build();
////    }
////
////    private TaskDtos.AttachmentResponse toAttachmentResponse(TaskAttachment a) {
////        return TaskDtos.AttachmentResponse.builder()
////                .id(a.getId())
////                .taskId(a.getTask().getId())
////                .uploadedBy(toUserRef(a.getUploadedBy()))
////                .fileName(a.getFileName())
////                .fileUrl(a.getFileUrl())
////                .fileSize(a.getFileSize())
////                .fileType(a.getFileType())
////                .createdAt(a.getCreatedAt())
////                .build();
////    }
////}
//
//package com.workanalytics.backend.service.impl;
//
//import com.workanalytics.backend.dto.common.PageResponse;
//import com.workanalytics.backend.dto.task.TaskDtos;
//import com.workanalytics.backend.entity.*;
//import com.workanalytics.backend.enums.*;
//import com.workanalytics.backend.exception.*;
//import com.workanalytics.backend.repository.*;
//import com.workanalytics.backend.service.*;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.*;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.*;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class TaskServiceImpl implements TaskService {
//
//    private final TaskRepository            taskRepository;
//    private final TaskCommentRepository     taskCommentRepository;
//    private final TaskAttachmentRepository  taskAttachmentRepository;
//    private final TaskWatcherRepository     taskWatcherRepository;
//    private final ProjectRepository         projectRepository;
//    private final ProjectMemberRepository   projectMemberRepository;
//    private final UserRepository            userRepository;
//    private final TagRepository             tagRepository;
//    private final ActivityLogRepository     activityLogRepository;
//    private final NotificationService       notificationService;
//    private final AchievementService        achievementService;
//
//    // ── Listing ───────────────────────────────────────────────────────────────
//
//    @Override
//    @Transactional(readOnly = true)
//    public PageResponse<TaskDtos.TaskResponse> getAllTasks(
//            Long callerId, boolean isManager,
//            Long projectId, Long assignedTo, TaskStatus status,
//            TaskType type, PriorityLevel priority, String search,
//            int page, int limit) {
//
//        // Employees can only see their own tasks unless filtering by project
//        Long filterAssignedTo = isManager ? assignedTo : callerId;
//
//        Pageable pageable = PageRequest.of(page - 1, limit);
//        Page<Task> result = taskRepository.findAllFiltered(
//                projectId, filterAssignedTo, status, type, priority, search, pageable);
//
//        return PageResponse.of(result.map(this::toResponse));
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public TaskDtos.TaskResponse getTaskById(Long id, Long callerId) {
//        Task task = findActiveTask(id);
//        assertTaskAccess(task, callerId);
//        return toResponse(task);
//    }
//
//    // ── CRUD ─────────────────────────────────────────────────────────────────
//
//    @Override
//    @Transactional
//    public TaskDtos.TaskResponse createTask(TaskDtos.CreateTaskRequest req,
//                                            Long callerId, boolean isManager) {
//        Project project = projectRepository.findByIdAndDeletedAtIsNull(req.getProjectId())
//                .orElseThrow(() -> new ResourceNotFoundException("Project", req.getProjectId()));
//
//        // Assert caller is a member of the project
//        if (!projectMemberRepository.existsByProjectIdAndUserId(project.getId(), callerId)) {
//            throw new ForbiddenException("You are not a member of this project");
//        }
//
//        User assignedBy = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
//
//        // Employees can only assign to themselves
//        Long assignToId = req.getAssignedTo();
//        if (!isManager) {
//            assignToId = callerId;
//        }
//
//        // Lambda requires effectively final — copy after all reassignments are done
//        final Long finalAssignToId = assignToId;
//
//        User assignedTo = null;
//        if (finalAssignToId != null) {
//            assignedTo = userRepository.findByIdAndDeletedAtIsNull(finalAssignToId)
//                    .orElseThrow(() -> new ResourceNotFoundException("User", finalAssignToId));
//            // Verify assignee is a project member
//            if (!projectMemberRepository.existsByProjectIdAndUserId(project.getId(), finalAssignToId)) {
//                throw new BadRequestException("Assignee is not a member of this project");
//            }
//        }
//
//        Task task = Task.builder()
//                .title(req.getTitle())
//                .description(req.getDescription())
//                .type(req.getType() != null ? req.getType() : TaskType.TASK)
//                .status(req.getStatus() != null ? req.getStatus() : TaskStatus.TO_DO)
//                .priority(req.getPriority())
//                .project(project)
//                .assignedTo(assignedTo)
//                .assignedBy(assignedBy)
//                .estimatedHours(req.getEstimatedHours())
//                .progress(req.getProgress() != null ? req.getProgress() : BigDecimal.ZERO)
//                .startDate(req.getStartDate())
//                .dueDate(req.getDueDate())
//                .storyPoints(req.getStoryPoints())
//                .isBlocked(false)
//                .orderIndex(0)
//                .build();
//
//        taskRepository.save(task);
//        saveTags(task, req.getTags());
//
//        // Notify assignee
//        if (assignedTo != null && !assignedTo.getId().equals(callerId)) {
//            notificationService.send(
//                    assignedTo.getId(),
//                    NotificationType.TASK_ASSIGNED,
//                    "New task assigned",
//                    assignedBy.getName() + " assigned you: " + task.getTitle(),
//                    Map.of("taskId", task.getId(), "projectId", project.getId()));
//        }
//
//        logActivity(callerId, "TASK_CREATED", "TASK", task.getId(),
//                Map.of("title", task.getTitle()));
//
//        return toResponse(task);
//    }
//
//    @Override
//    @Transactional
//    public TaskDtos.TaskResponse updateTask(Long id, TaskDtos.UpdateTaskRequest req,
//                                            Long callerId, boolean isManager) {
//        Task task = findActiveTask(id);
//        assertTaskAccess(task, callerId);
//
//        Map<String, Object> changes = new HashMap<>();
//
//        if (req.getTitle()       != null) { changes.put("title", task.getTitle()); task.setTitle(req.getTitle()); }
//        if (req.getDescription() != null) task.setDescription(req.getDescription());
//        if (req.getType()        != null) task.setType(req.getType());
//        if (req.getPriority()    != null) { changes.put("priority", task.getPriority()); task.setPriority(req.getPriority()); }
//        if (req.getStartDate()   != null) task.setStartDate(req.getStartDate());
//        if (req.getDueDate()     != null) task.setDueDate(req.getDueDate());
//        if (req.getEstimatedHours() != null) task.setEstimatedHours(req.getEstimatedHours());
//        if (req.getStoryPoints() != null) task.setStoryPoints(req.getStoryPoints());
//        if (req.getIsBlocked()   != null) task.setIsBlocked(req.getIsBlocked());
//        if (req.getBlockedReason()!= null) task.setBlockedReason(req.getBlockedReason());
//        if (req.getOrderIndex()  != null) task.setOrderIndex(req.getOrderIndex());
//
//        if (req.getProgress() != null) {
//            changes.put("progress", task.getProgress());
//            task.setProgress(req.getProgress());
//        }
//
//        // Status change
//        if (req.getStatus() != null && req.getStatus() != task.getStatus()) {
//            changes.put("statusFrom", task.getStatus());
//            changes.put("statusTo",   req.getStatus());
//            task.setStatus(req.getStatus());
//            handleStatusChange(task, req.getStatus(), callerId);
//        }
//
//        // Reassignment — manager only
//        if (req.getAssignedTo() != null && isManager) {
//            User newAssignee = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
//                    .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));
//            task.setAssignedTo(newAssignee);
//            notifyTaskUpdate(task, newAssignee.getId(), callerId);
//        }
//
//        if (req.getTags() != null) saveTags(task, req.getTags());
//
//        taskRepository.save(task);
//        notifyWatchers(task, callerId, NotificationType.TASK_UPDATED, task.getTitle() + " was updated");
//        logActivity(callerId, "TASK_UPDATED", "TASK", task.getId(), changes);
//
//        return toResponse(task);
//    }
//
//    @Override
//    @Transactional
//    public void deleteTask(Long id, Long callerId, boolean isManager) {
//        Task task = findActiveTask(id);
//        if (!isManager && !callerId.equals(task.getAssignedBy().getId())) {
//            throw new ForbiddenException("Only the task creator or a manager can delete this task");
//        }
//        taskRepository.softDeleteSubtasksByParentId(id, LocalDateTime.now());
//        taskRepository.softDeleteById(id, LocalDateTime.now());
//        logActivity(callerId, "TASK_DELETED", "TASK", id, Map.of("title", task.getTitle()));
//    }
//
//    // ── Status / Progress / Assignment ────────────────────────────────────────
//
//    @Override
//    @Transactional
//    public TaskDtos.TaskResponse updateTaskStatus(Long id, TaskDtos.UpdateTaskStatusRequest req,
//                                                  Long callerId, boolean isManager) {
//        Task task = findActiveTask(id);
//        assertTaskAccess(task, callerId);
//
//        TaskStatus oldStatus = task.getStatus();
//        task.setStatus(req.getStatus());
//        handleStatusChange(task, req.getStatus(), callerId);
//        taskRepository.save(task);
//
//        notifyWatchers(task, callerId, NotificationType.TASK_UPDATED,
//                task.getTitle() + " status changed to " + req.getStatus());
//        logActivity(callerId, "STATUS_CHANGED", "TASK", id,
//                Map.of("from", oldStatus, "to", req.getStatus()));
//
//        return toResponse(task);
//    }
//
//    @Override
//    @Transactional
//    public TaskDtos.TaskResponse updateTaskProgress(Long id, TaskDtos.UpdateTaskProgressRequest req,
//                                                    Long callerId) {
//        Task task = findActiveTask(id);
//        assertTaskAccess(task, callerId);
//        task.setProgress(req.getProgress());
//
//        // Auto-complete if progress hits 100
//        if (req.getProgress().compareTo(new BigDecimal("100")) >= 0
//                && task.getStatus() != TaskStatus.DONE) {
//            task.setStatus(TaskStatus.DONE);
//            handleStatusChange(task, TaskStatus.DONE, callerId);
//        }
//
//        taskRepository.save(task);
//        logActivity(callerId, "PROGRESS_UPDATED", "TASK", id,
//                Map.of("progress", req.getProgress()));
//
//        return toResponse(task);
//    }
//
//    @Override
//    @Transactional
//    public TaskDtos.TaskResponse assignTask(Long id, TaskDtos.AssignTaskRequest req, Long callerId) {
//        Task task = findActiveTask(id);
//        User newAssignee = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
//                .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));
//
//        if (!projectMemberRepository.existsByProjectIdAndUserId(
//                task.getProject().getId(), req.getAssignedTo())) {
//            throw new BadRequestException("User is not a member of the project");
//        }
//
//        task.setAssignedTo(newAssignee);
//        taskRepository.save(task);
//
//        notifyTaskUpdate(task, newAssignee.getId(), callerId);
//        logActivity(callerId, "TASK_ASSIGNED", "TASK", id,
//                Map.of("assignedTo", req.getAssignedTo()));
//
//        return toResponse(task);
//    }
//
//    // ── Subtasks ──────────────────────────────────────────────────────────────
//
//    @Override
//    @Transactional
//    public TaskDtos.TaskResponse createSubtask(Long parentId, TaskDtos.CreateSubtaskRequest req,
//                                               Long callerId, boolean isManager) {
//        Task parent = findActiveTask(parentId);
//        User assignedBy = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
//
//        User assignedTo = null;
//        if (req.getAssignedTo() != null) {
//            assignedTo = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
//                    .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));
//        }
//
//        Task subtask = Task.builder()
//                .title(req.getTitle())
//                .description(req.getDescription())
//                .type(TaskType.SUB_TASK)
//                .status(TaskStatus.TO_DO)
//                .priority(req.getPriority() != null ? req.getPriority() : PriorityLevel.MEDIUM)
//                .project(parent.getProject())
//                .parentTask(parent)
//                .assignedTo(assignedTo)
//                .assignedBy(assignedBy)
//                .estimatedHours(req.getEstimatedHours())
//                .dueDate(req.getDueDate())
//                .progress(BigDecimal.ZERO)
//                .isBlocked(false)
//                .orderIndex(0)
//                .build();
//
//        taskRepository.save(subtask);
//        return toResponse(subtask);
//    }
//
//    // ── Comments ──────────────────────────────────────────────────────────────
//
//    @Override
//    @Transactional(readOnly = true)
//    public PageResponse<TaskDtos.CommentResponse> getComments(Long taskId, Long callerId,
//                                                              int page, int limit) {
//        findActiveTask(taskId); // existence check
//        Pageable pageable = PageRequest.of(page - 1, limit);
//        var pageResult = taskCommentRepository.findTopLevelByTaskId(taskId, pageable);
//        return PageResponse.of(pageResult.map(this::toCommentResponse));
//    }
//
//    @Override
//    @Transactional
//    public TaskDtos.CommentResponse addComment(Long taskId, TaskDtos.CreateCommentRequest req,
//                                               Long callerId) {
//        Task task = findActiveTask(taskId);
//        User user = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
//
//        TaskComment parent = null;
//        if (req.getParentCommentId() != null) {
//            parent = taskCommentRepository.findByIdAndDeletedAtIsNull(req.getParentCommentId())
//                    .orElseThrow(() -> new ResourceNotFoundException(
//                            "Comment", req.getParentCommentId()));
//        }
//
//        TaskComment comment = TaskComment.builder()
//                .task(task)
//                .user(user)
//                .parentComment(parent)
//                .comment(req.getComment())
//                .mentionsRaw(req.getMentions() != null ? req.getMentions().stream().map(String::valueOf).reduce((a,b)->a+","+b).orElse("") : "")
//                .isEdited(false)
//                .build();
//
//        taskCommentRepository.save(comment);
//
//        // Notify mentioned users
//        if (req.getMentions() != null) {
//            req.getMentions().forEach(mentionedId ->
//                    notificationService.send(
//                            (long) mentionedId,
//                            NotificationType.MENTION,
//                            "You were mentioned",
//                            user.getName() + " mentioned you in: " + task.getTitle(),
//                            Map.of("taskId", taskId, "commentId", comment.getId())));
//        }
//
//        // Notify task watchers (excluding commenter)
//        notifyWatchers(task, callerId, NotificationType.COMMENT_ADDED,
//                user.getName() + " commented on " + task.getTitle());
//
//        logActivity(callerId, "COMMENT_ADDED", "TASK", taskId,
//                Map.of("commentId", comment.getId()));
//
//        return toCommentResponse(comment);
//    }
//
//    // ── Attachments ───────────────────────────────────────────────────────────
//
//    @Override
//    @Transactional
//    public TaskDtos.AttachmentResponse uploadAttachment(Long taskId, MultipartFile file,
//                                                        Long callerId) {
//        Task task = findActiveTask(taskId);
//        User uploader = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
//
//        // TODO: integrate S3/Azure storage service for actual file upload
//        // For now storing filename as URL placeholder
//        String fileUrl = "/uploads/tasks/" + taskId + "/" + file.getOriginalFilename();
//
//        TaskAttachment attachment = TaskAttachment.builder()
//                .task(task)
//                .uploadedBy(uploader)
//                .fileName(file.getOriginalFilename())
//                .fileUrl(fileUrl)
//                .fileSize(file.getSize())
//                .fileType(file.getContentType())
//                .build();
//
//        taskAttachmentRepository.save(attachment);
//        logActivity(callerId, "ATTACHMENT_UPLOADED", "TASK", taskId,
//                Map.of("fileName", file.getOriginalFilename()));
//
//        return toAttachmentResponse(attachment);
//    }
//
//    @Override
//    @Transactional
//    public void deleteAttachment(Long taskId, Long attachmentId, Long callerId, boolean isManager) {
//        TaskAttachment attachment = taskAttachmentRepository.findByIdAndTaskId(attachmentId, taskId)
//                .orElseThrow(() -> new ResourceNotFoundException("Attachment", attachmentId));
//
//        if (!isManager && !attachment.getUploadedBy().getId().equals(callerId)) {
//            throw new ForbiddenException("Only the uploader or a manager can delete attachments");
//        }
//
//        taskAttachmentRepository.delete(attachment);
//        logActivity(callerId, "ATTACHMENT_DELETED", "TASK", taskId,
//                Map.of("fileName", attachment.getFileName()));
//    }
//
//    // ── Watchers ──────────────────────────────────────────────────────────────
//
//    @Override
//    @Transactional
//    public void addWatcher(Long taskId, Long userId) {
//        if (taskWatcherRepository.existsByTaskIdAndUserId(taskId, userId)) return;
//        Task task = findActiveTask(taskId);
//        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElseThrow();
//        TaskWatcher watcher = TaskWatcher.builder().task(task).user(user).build();
//        taskWatcherRepository.save(watcher);
//    }
//
//    @Override
//    @Transactional
//    public void removeWatcher(Long taskId, Long userId) {
//        taskWatcherRepository.deleteByTaskIdAndUserId(taskId, userId);
//    }
//
//    // ── Private helpers ───────────────────────────────────────────────────────
//
//    private Task findActiveTask(Long id) {
//        return taskRepository.findByIdAndDeletedAtIsNull(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
//    }
//
//    private void assertTaskAccess(Task task, Long callerId) {
//        boolean isAssignee  = task.getAssignedTo() != null
//                && task.getAssignedTo().getId().equals(callerId);
//        boolean isAssigner  = task.getAssignedBy().getId().equals(callerId);
//        boolean isMember    = projectMemberRepository
//                .existsByProjectIdAndUserId(task.getProject().getId(), callerId);
//        if (!isAssignee && !isAssigner && !isMember) {
//            throw new ForbiddenException("You do not have access to this task");
//        }
//    }
//
//    private void handleStatusChange(Task task, TaskStatus newStatus, Long callerId) {
//        if (newStatus == TaskStatus.DONE) {
//            task.setProgress(new BigDecimal("100"));
//            // Trigger XP and achievement evaluation
//            if (task.getAssignedTo() != null) {
//                achievementService.onTaskCompleted(task.getAssignedTo().getId(), task.getId());
//            }
//            // Notify task watchers
//            notifyWatchers(task, callerId, NotificationType.TASK_COMPLETED,
//                    task.getTitle() + " has been completed");
//        }
//    }
//
//    private void notifyWatchers(Task task, Long excludeUserId,
//                                NotificationType type, String... messageArgs) {
//        // Build simple notification type TASK_UPDATED / TASK_COMPLETED / COMMENT_ADDED
//        String message = messageArgs.length > 0 ? messageArgs[0] : task.getTitle();
//        taskWatcherRepository.findWatcherUserIdsByTaskId(task.getId())
//                .stream()
//                .filter(uid -> !uid.equals(excludeUserId))
//                .forEach(uid -> notificationService.send(
//                        uid, type, "Task update", message,
//                        Map.of("taskId", task.getId(),
//                                "projectId", task.getProject().getId())));
//    }
//
//    private void notifyTaskUpdate(Task task, Long assigneeId, Long callerId) {
//        User assigner = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
//        notificationService.send(
//                assigneeId,
//                NotificationType.TASK_ASSIGNED,
//                "Task assigned",
//                assigner.getName() + " assigned you: " + task.getTitle(),
//                Map.of("taskId", task.getId(), "projectId", task.getProject().getId()));
//    }
//
//    private void logActivity(Long userId, String action, String entityType,
//                             Long entityId, Map<String, Object> details) {
//        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);
//        if (user == null) return;
//        ActivityLog log = ActivityLog.builder()
//                .user(user)
//                .action(action)
//                .entityType(entityType)
//                .entityId(entityId)
//                .details(details)
//                .build();
//        activityLogRepository.save(log);
//    }
//
//    private void saveTags(Task task, List<String> tagNames) {
//        if (tagNames == null) return;
//        task.getTags().clear();
//        for (String name : tagNames) {
//            String normalized = name.trim().toLowerCase();
//            Tag tag = tagRepository.findByNameIgnoreCase(normalized)
//                    .orElseGet(() -> tagRepository.save(
//                            Tag.builder().name(normalized).build()));
//            task.getTags().add(tag);
//        }
//    }
//
//    // ── Mapping ───────────────────────────────────────────────────────────────
//
//    private TaskDtos.TaskResponse toResponse(Task task) {
//        List<TaskDtos.SubtaskResponse> subtasks = task.getSubtasks()
//                .stream()
//                .filter(s -> s.getDeletedAt() == null)
//                .map(s -> TaskDtos.SubtaskResponse.builder()
//                        .id(s.getId())
//                        .title(s.getTitle())
//                        .status(s.getStatus())
//                        .priority(s.getPriority())
//                        .progress(s.getProgress())
//                        .assignedTo(s.getAssignedTo() != null
//                                ? toUserRef(s.getAssignedTo()) : null)
//                        .dueDate(s.getDueDate())
//                        .build())
//                .toList();
//
//        List<String> tags = task.getTags().stream().map(Tag::getName).toList();
//        List<Long>   watcherIds = taskWatcherRepository.findWatcherUserIdsByTaskId(task.getId());
//        List<TaskDtos.AttachmentResponse> attachments =
//                taskAttachmentRepository.findByTaskIdOrderByCreatedAtDesc(task.getId())
//                        .stream().map(this::toAttachmentResponse).toList();
//
//        long commentCount    = taskCommentRepository.countTopLevelByTaskId(task.getId());
//        long attachmentCount = taskAttachmentRepository.countByTaskId(task.getId());
//
//        return TaskDtos.TaskResponse.builder()
//                .id(task.getId())
//                .title(task.getTitle())
//                .description(task.getDescription())
//                .type(task.getType())
//                .status(task.getStatus())
//                .priority(task.getPriority())
//                .projectId(task.getProject().getId())
//                .projectName(task.getProject().getName())
//                .parentTaskId(task.getParentTask() != null ? task.getParentTask().getId() : null)
//                .subtasks(subtasks)
//                .assignedTo(task.getAssignedTo() != null ? toUserRef(task.getAssignedTo()) : null)
//                .assignedBy(toUserRef(task.getAssignedBy()))
//                .estimatedHours(task.getEstimatedHours())
//                .loggedHours(task.getLoggedHours())
//                .progress(task.getProgress())
//                .startDate(task.getStartDate())
//                .dueDate(task.getDueDate())
//                .completedDate(task.getCompletedDate())
//                .storyPoints(task.getStoryPoints())
//                .sprintId(task.getSprintId())
//                .isBlocked(task.getIsBlocked())
//                .blockedReason(task.getBlockedReason())
//                .tags(tags)
//                .commentCount((int) commentCount)
//                .attachmentCount((int) attachmentCount)
//                .watcherIds(watcherIds)
//                .attachments(attachments)
//                .orderIndex(task.getOrderIndex())
//                .createdAt(task.getCreatedAt())
//                .updatedAt(task.getUpdatedAt())
//                .build();
//    }
//
//    private TaskDtos.UserRef toUserRef(User user) {
//        return TaskDtos.UserRef.builder()
//                .id(user.getId())
//                .name(user.getName())
//                .avatar(user.getAvatar())
//                .build();
//    }
//
//    private TaskDtos.CommentResponse toCommentResponse(TaskComment c) {
//        List<TaskDtos.CommentResponse> replies = c.getReplies()
//                .stream()
//                .filter(r -> r.getDeletedAt() == null)
//                .map(this::toCommentResponse)
//                .toList();
//
//        return TaskDtos.CommentResponse.builder()
//                .id(c.getId())
//                .taskId(c.getTask().getId())
//                .user(toUserRef(c.getUser()))
//                .parentCommentId(c.getParentComment() != null
//                        ? c.getParentComment().getId() : null)
//                .comment(c.isDeleted() ? "[deleted]" : c.getComment())
//                .mentions(c.getMentions())
//                .isEdited(c.getIsEdited())
//                .replies(replies)
//                .createdAt(c.getCreatedAt())
//                .updatedAt(c.getUpdatedAt())
//                .deleted(c.isDeleted())
//                .build();
//    }
//
//    private TaskDtos.AttachmentResponse toAttachmentResponse(TaskAttachment a) {
//        return TaskDtos.AttachmentResponse.builder()
//                .id(a.getId())
//                .taskId(a.getTask().getId())
//                .uploadedBy(toUserRef(a.getUploadedBy()))
//                .fileName(a.getFileName())
//                .fileUrl(a.getFileUrl())
//                .fileSize(a.getFileSize())
//                .fileType(a.getFileType())
//                .createdAt(a.getCreatedAt())
//                .build();
//    }
//}

package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.task.TaskDtos;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.enums.*;
import com.workanalytics.backend.exception.*;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository            taskRepository;
    private final TaskCommentRepository     taskCommentRepository;
    private final TaskAttachmentRepository  taskAttachmentRepository;
    private final TaskWatcherRepository     taskWatcherRepository;
    private final ProjectRepository         projectRepository;
    private final ProjectMemberRepository   projectMemberRepository;
    private final UserRepository            userRepository;
    private final TagRepository             tagRepository;
    private final ActivityLogRepository     activityLogRepository;
    private final NotificationService       notificationService;
    private final AchievementService        achievementService;

    // ── Listing ───────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskDtos.TaskResponse> getAllTasks(
            Long callerId, boolean isManager,
            Long projectId, Long assignedTo, TaskStatus status,
            TaskType type, PriorityLevel priority, String search,
            int page, int limit) {

        // Employees can only see their own tasks unless filtering by project
        Long filterAssignedTo = isManager ? assignedTo : callerId;

        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<Task> result = taskRepository.findAllFiltered(
                projectId, filterAssignedTo, status, type, priority, search, pageable);

        return PageResponse.of(result.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskDtos.TaskResponse getTaskById(Long id, Long callerId) {
        Task task = findActiveTask(id);
        assertTaskAccess(task, callerId);
        return toResponse(task);
    }

    // ── CRUD ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public TaskDtos.TaskResponse createTask(TaskDtos.CreateTaskRequest req,
                                            Long callerId, boolean isManager) {
        Project project = projectRepository.findByIdAndDeletedAtIsNull(req.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", req.getProjectId()));

        // Assert caller is a member of the project
        if (!projectMemberRepository.existsByProjectIdAndUserId(project.getId(), callerId)) {
            throw new ForbiddenException("You are not a member of this project");
        }

        User assignedBy = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();

        // Employees can only assign to themselves
        Long assignToId = req.getAssignedTo();
        if (!isManager) {
            assignToId = callerId;
        }

        // Lambda requires effectively final — copy after all reassignments are done
        final Long finalAssignToId = assignToId;

        User assignedTo = null;
        if (finalAssignToId != null) {
            assignedTo = userRepository.findByIdAndDeletedAtIsNull(finalAssignToId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", finalAssignToId));
            // Verify assignee is a project member
            if (!projectMemberRepository.existsByProjectIdAndUserId(project.getId(), finalAssignToId)) {
                throw new BadRequestException("Assignee is not a member of this project");
            }
        }

        Task task = Task.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .type(req.getType() != null ? req.getType() : TaskType.TASK)
                .status(req.getStatus() != null ? req.getStatus() : TaskStatus.TO_DO)
                .priority(req.getPriority())
                .project(project)
                .assignedTo(assignedTo)
                .assignedBy(assignedBy)
                .estimatedHours(req.getEstimatedHours())
                .progress(req.getProgress() != null ? req.getProgress() : BigDecimal.ZERO)
                .startDate(req.getStartDate())
                .dueDate(req.getDueDate())
                .storyPoints(req.getStoryPoints())
                .isBlocked(false)
                .orderIndex(0)
                .build();

        taskRepository.save(task);
        saveTags(task, req.getTags());

        // Notify assignee
        if (assignedTo != null && !assignedTo.getId().equals(callerId)) {
            notificationService.send(
                    assignedTo.getId(),
                    NotificationType.TASK_ASSIGNED,
                    "New task assigned",
                    assignedBy.getName() + " assigned you: " + task.getTitle(),
                    Map.of("taskId", task.getId(), "projectId", project.getId()));
        }

        logActivity(callerId, "TASK_CREATED", "TASK", task.getId(),
                Map.of("title", task.getTitle()));

        return toResponse(task);
    }

    @Override
    @Transactional
    public TaskDtos.TaskResponse updateTask(Long id, TaskDtos.UpdateTaskRequest req,
                                            Long callerId, boolean isManager) {
        Task task = findActiveTask(id);
        assertTaskAccess(task, callerId);

        Map<String, Object> changes = new HashMap<>();

        if (req.getTitle()       != null) { changes.put("title", task.getTitle()); task.setTitle(req.getTitle()); }
        if (req.getDescription() != null) task.setDescription(req.getDescription());
        if (req.getType()        != null) task.setType(req.getType());
        if (req.getPriority()    != null) { changes.put("priority", task.getPriority()); task.setPriority(req.getPriority()); }
        if (req.getStartDate()   != null) task.setStartDate(req.getStartDate());
        if (req.getDueDate()     != null) task.setDueDate(req.getDueDate());
        if (req.getEstimatedHours() != null) task.setEstimatedHours(req.getEstimatedHours());
        if (req.getStoryPoints() != null) task.setStoryPoints(req.getStoryPoints());
        if (req.getIsBlocked()   != null) task.setIsBlocked(req.getIsBlocked());
        if (req.getBlockedReason()!= null) task.setBlockedReason(req.getBlockedReason());
        if (req.getOrderIndex()  != null) task.setOrderIndex(req.getOrderIndex());

        if (req.getProgress() != null) {
            changes.put("progress", task.getProgress());
            task.setProgress(req.getProgress());
        }

        // Status change
        if (req.getStatus() != null && req.getStatus() != task.getStatus()) {
            changes.put("statusFrom", task.getStatus());
            changes.put("statusTo",   req.getStatus());
            task.setStatus(req.getStatus());
            handleStatusChange(task, req.getStatus(), callerId);
        }

        // Reassignment — manager only
        if (req.getAssignedTo() != null && isManager) {
            User newAssignee = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
                    .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));
            task.setAssignedTo(newAssignee);
            notifyTaskUpdate(task, newAssignee.getId(), callerId);
        }

        if (req.getTags() != null) saveTags(task, req.getTags());

        taskRepository.save(task);
        notifyWatchers(task, callerId, NotificationType.TASK_UPDATED, task.getTitle() + " was updated");
        logActivity(callerId, "TASK_UPDATED", "TASK", task.getId(), changes);

        return toResponse(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long id, Long callerId, boolean isManager) {
        Task task = findActiveTask(id);
        if (!isManager && !callerId.equals(task.getAssignedBy().getId())) {
            throw new ForbiddenException("Only the task creator or a manager can delete this task");
        }
        taskRepository.softDeleteSubtasksByParentId(id, LocalDateTime.now());
        taskRepository.softDeleteById(id, LocalDateTime.now());
        logActivity(callerId, "TASK_DELETED", "TASK", id, Map.of("title", task.getTitle()));
    }

    // ── Status / Progress / Assignment ────────────────────────────────────────

    @Override
    @Transactional
    public TaskDtos.TaskResponse updateTaskStatus(Long id, TaskDtos.UpdateTaskStatusRequest req,
                                                  Long callerId, boolean isManager) {
        Task task = findActiveTask(id);
        assertTaskAccess(task, callerId);

        TaskStatus oldStatus = task.getStatus();
        task.setStatus(req.getStatus());
        handleStatusChange(task, req.getStatus(), callerId);
        taskRepository.save(task);

        notifyWatchers(task, callerId, NotificationType.TASK_UPDATED,
                task.getTitle() + " status changed to " + req.getStatus());
        logActivity(callerId, "STATUS_CHANGED", "TASK", id,
                Map.of("from", oldStatus, "to", req.getStatus()));

        return toResponse(task);
    }

    @Override
    @Transactional
    public TaskDtos.TaskResponse updateTaskProgress(Long id, TaskDtos.UpdateTaskProgressRequest req,
                                                    Long callerId) {
        Task task = findActiveTask(id);
        assertTaskAccess(task, callerId);
        task.setProgress(req.getProgress());

        // Auto-complete if progress hits 100
        if (req.getProgress().compareTo(new BigDecimal("100")) >= 0
                && task.getStatus() != TaskStatus.DONE) {
            task.setStatus(TaskStatus.DONE);
            handleStatusChange(task, TaskStatus.DONE, callerId);
        }

        taskRepository.save(task);
        logActivity(callerId, "PROGRESS_UPDATED", "TASK", id,
                Map.of("progress", req.getProgress()));

        return toResponse(task);
    }

    @Override
    @Transactional
    public TaskDtos.TaskResponse assignTask(Long id, TaskDtos.AssignTaskRequest req, Long callerId) {
        Task task = findActiveTask(id);
        User newAssignee = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
                .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));

        if (!projectMemberRepository.existsByProjectIdAndUserId(
                task.getProject().getId(), req.getAssignedTo())) {
            throw new BadRequestException("User is not a member of the project");
        }

        task.setAssignedTo(newAssignee);
        taskRepository.save(task);

        notifyTaskUpdate(task, newAssignee.getId(), callerId);
        logActivity(callerId, "TASK_ASSIGNED", "TASK", id,
                Map.of("assignedTo", req.getAssignedTo()));

        return toResponse(task);
    }

    // ── Subtasks ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public TaskDtos.TaskResponse createSubtask(Long parentId, TaskDtos.CreateSubtaskRequest req,
                                               Long callerId, boolean isManager) {
        Task parent = findActiveTask(parentId);
        User assignedBy = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();

        User assignedTo = null;
        if (req.getAssignedTo() != null) {
            assignedTo = userRepository.findByIdAndDeletedAtIsNull(req.getAssignedTo())
                    .orElseThrow(() -> new ResourceNotFoundException("User", req.getAssignedTo()));
        }

        Task subtask = Task.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .type(TaskType.SUB_TASK)
                .status(TaskStatus.TO_DO)
                .priority(req.getPriority() != null ? req.getPriority() : PriorityLevel.MEDIUM)
                .project(parent.getProject())
                .parentTask(parent)
                .assignedTo(assignedTo)
                .assignedBy(assignedBy)
                .estimatedHours(req.getEstimatedHours())
                .dueDate(req.getDueDate())
                .progress(BigDecimal.ZERO)
                .isBlocked(false)
                .orderIndex(0)
                .build();

        taskRepository.save(subtask);
        return toResponse(subtask);
    }

    // ── Comments ──────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskDtos.CommentResponse> getComments(Long taskId, Long callerId,
                                                              int page, int limit) {
        findActiveTask(taskId); // existence check
        Pageable pageable = PageRequest.of(page - 1, limit);
        var pageResult = taskCommentRepository.findTopLevelByTaskId(taskId, pageable);
        return PageResponse.of(pageResult.map(this::toCommentResponse));
    }

    @Override
    @Transactional
    public TaskDtos.CommentResponse addComment(Long taskId, TaskDtos.CreateCommentRequest req,
                                               Long callerId) {
        Task task = findActiveTask(taskId);
        User user = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();

        TaskComment parent = null;
        if (req.getParentCommentId() != null) {
            parent = taskCommentRepository.findByIdAndDeletedAtIsNull(req.getParentCommentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Comment", req.getParentCommentId()));
        }

        // Resolve mentioned user IDs to User entities
        Set<User> mentionedUsers = new java.util.HashSet<>();
        if (req.getMentionUserIds() != null) {
            for (Long mentionId : req.getMentionUserIds()) {
                userRepository.findByIdAndDeletedAtIsNull(mentionId)
                        .ifPresent(mentionedUsers::add);
            }
        }

        TaskComment comment = TaskComment.builder()
                .task(task)
                .user(user)
                .parentComment(parent)
                .comment(req.getComment())
                .mentions(mentionedUsers)
                .isEdited(false)
                .build();

        taskCommentRepository.save(comment);

        // Notify each mentioned user
        mentionedUsers.forEach(mentioned ->
                notificationService.send(
                        mentioned.getId(),
                        NotificationType.MENTION,
                        "You were mentioned",
                        user.getName() + " mentioned you in: " + task.getTitle(),
                        Map.of("taskId", taskId, "commentId", comment.getId())));

        // Notify task watchers (excluding commenter)
        notifyWatchers(task, callerId, NotificationType.COMMENT_ADDED,
                user.getName() + " commented on " + task.getTitle());

        logActivity(callerId, "COMMENT_ADDED", "TASK", taskId,
                Map.of("commentId", comment.getId()));

        return toCommentResponse(comment);
    }

    // ── Attachments ───────────────────────────────────────────────────────────

    @Override
    @Transactional
    public TaskDtos.AttachmentResponse uploadAttachment(Long taskId, MultipartFile file,
                                                        Long callerId) {
        Task task = findActiveTask(taskId);
        User uploader = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();

        // TODO: integrate S3/Azure storage service for actual file upload
        // For now storing filename as URL placeholder
        String fileUrl = "/uploads/tasks/" + taskId + "/" + file.getOriginalFilename();

        TaskAttachment attachment = TaskAttachment.builder()
                .task(task)
                .uploadedBy(uploader)
                .fileName(file.getOriginalFilename())
                .fileUrl(fileUrl)
                .fileSize(file.getSize())
                .fileType(file.getContentType())
                .build();

        taskAttachmentRepository.save(attachment);
        logActivity(callerId, "ATTACHMENT_UPLOADED", "TASK", taskId,
                Map.of("fileName", file.getOriginalFilename()));

        return toAttachmentResponse(attachment);
    }

    @Override
    @Transactional
    public void deleteAttachment(Long taskId, Long attachmentId, Long callerId, boolean isManager) {
        TaskAttachment attachment = taskAttachmentRepository.findByIdAndTaskId(attachmentId, taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment", attachmentId));

        if (!isManager && !attachment.getUploadedBy().getId().equals(callerId)) {
            throw new ForbiddenException("Only the uploader or a manager can delete attachments");
        }

        taskAttachmentRepository.delete(attachment);
        logActivity(callerId, "ATTACHMENT_DELETED", "TASK", taskId,
                Map.of("fileName", attachment.getFileName()));
    }

    // ── Watchers ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void addWatcher(Long taskId, Long userId) {
        if (taskWatcherRepository.existsByTaskIdAndUserId(taskId, userId)) return;
        Task task = findActiveTask(taskId);
        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElseThrow();
        TaskWatcher watcher = TaskWatcher.builder().task(task).user(user).build();
        taskWatcherRepository.save(watcher);
    }

    @Override
    @Transactional
    public void removeWatcher(Long taskId, Long userId) {
        taskWatcherRepository.deleteByTaskIdAndUserId(taskId, userId);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Task findActiveTask(Long id) {
        return taskRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private void assertTaskAccess(Task task, Long callerId) {
        boolean isAssignee  = task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(callerId);
        boolean isAssigner  = task.getAssignedBy().getId().equals(callerId);
        boolean isMember    = projectMemberRepository
                .existsByProjectIdAndUserId(task.getProject().getId(), callerId);
        if (!isAssignee && !isAssigner && !isMember) {
            throw new ForbiddenException("You do not have access to this task");
        }
    }

    private void handleStatusChange(Task task, TaskStatus newStatus, Long callerId) {
        if (newStatus == TaskStatus.DONE) {
            task.setProgress(new BigDecimal("100"));
            // Trigger XP and achievement evaluation
            if (task.getAssignedTo() != null) {
                achievementService.onTaskCompleted(task.getAssignedTo().getId(), task.getId());
            }
            // Notify task watchers
            notifyWatchers(task, callerId, NotificationType.TASK_COMPLETED,
                    task.getTitle() + " has been completed");
        }
    }

    private void notifyWatchers(Task task, Long excludeUserId,
                                NotificationType type, String... messageArgs) {
        // Build simple notification type TASK_UPDATED / TASK_COMPLETED / COMMENT_ADDED
        String message = messageArgs.length > 0 ? messageArgs[0] : task.getTitle();
        taskWatcherRepository.findWatcherUserIdsByTaskId(task.getId())
                .stream()
                .filter(uid -> !uid.equals(excludeUserId))
                .forEach(uid -> notificationService.send(
                        uid, type, "Task update", message,
                        Map.of("taskId", task.getId(),
                                "projectId", task.getProject().getId())));
    }

    private void notifyTaskUpdate(Task task, Long assigneeId, Long callerId) {
        User assigner = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
        notificationService.send(
                assigneeId,
                NotificationType.TASK_ASSIGNED,
                "Task assigned",
                assigner.getName() + " assigned you: " + task.getTitle(),
                Map.of("taskId", task.getId(), "projectId", task.getProject().getId()));
    }

    private void logActivity(Long userId, String action, String entityType,
                             Long entityId, Map<String, Object> details) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);
        if (user == null) return;
        ActivityLog log = ActivityLog.builder()
                .user(user)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .build();
        activityLogRepository.save(log);
    }

    private void saveTags(Task task, List<String> tagNames) {
        if (tagNames == null) return;
        task.getTags().clear();
        for (String name : tagNames) {
            String normalized = name.trim().toLowerCase();
            Tag tag = tagRepository.findByNameIgnoreCase(normalized)
                    .orElseGet(() -> tagRepository.save(
                            Tag.builder().name(normalized).build()));
            task.getTags().add(tag);
        }
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private TaskDtos.TaskResponse toResponse(Task task) {
        List<TaskDtos.SubtaskResponse> subtasks = task.getSubtasks()
                .stream()
                .filter(s -> s.getDeletedAt() == null)
                .map(s -> TaskDtos.SubtaskResponse.builder()
                        .id(s.getId())
                        .title(s.getTitle())
                        .status(s.getStatus())
                        .priority(s.getPriority())
                        .progress(s.getProgress())
                        .assignedTo(s.getAssignedTo() != null
                                ? toUserRef(s.getAssignedTo()) : null)
                        .dueDate(s.getDueDate())
                        .build())
                .toList();

        List<String> tags = task.getTags().stream().map(Tag::getName).toList();
        List<Long>   watcherIds = taskWatcherRepository.findWatcherUserIdsByTaskId(task.getId());
        List<TaskDtos.AttachmentResponse> attachments =
                taskAttachmentRepository.findByTaskIdOrderByCreatedAtDesc(task.getId())
                        .stream().map(this::toAttachmentResponse).toList();

        long commentCount    = taskCommentRepository.countTopLevelByTaskId(task.getId());
        long attachmentCount = taskAttachmentRepository.countByTaskId(task.getId());

        return TaskDtos.TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .type(task.getType())
                .status(task.getStatus())
                .priority(task.getPriority())
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .parentTaskId(task.getParentTask() != null ? task.getParentTask().getId() : null)
                .subtasks(subtasks)
                .assignedTo(task.getAssignedTo() != null ? toUserRef(task.getAssignedTo()) : null)
                .assignedBy(toUserRef(task.getAssignedBy()))
                .estimatedHours(task.getEstimatedHours())
                .loggedHours(task.getLoggedHours())
                .progress(task.getProgress())
                .startDate(task.getStartDate())
                .dueDate(task.getDueDate())
                .completedDate(task.getCompletedDate())
                .storyPoints(task.getStoryPoints())
                .sprintId(task.getSprintId())
                .isBlocked(task.getIsBlocked())
                .blockedReason(task.getBlockedReason())
                .tags(tags)
                .commentCount((int) commentCount)
                .attachmentCount((int) attachmentCount)
                .watcherIds(watcherIds)
                .attachments(attachments)
                .orderIndex(task.getOrderIndex())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }

    private TaskDtos.UserRef toUserRef(User user) {
        return TaskDtos.UserRef.builder()
                .id(user.getId())
                .name(user.getName())
                .avatar(user.getAvatar())
                .build();
    }

    private TaskDtos.CommentResponse toCommentResponse(TaskComment c) {
        List<TaskDtos.CommentResponse> replies = c.getReplies()
                .stream()
                .filter(r -> r.getDeletedAt() == null)
                .map(this::toCommentResponse)
                .toList();

        // Map mentioned users to UserRef (id + name + avatar) for frontend @mentions
        List<TaskDtos.UserRef> mentionRefs = c.getMentions().stream()
                .map(this::toUserRef)
                .toList();

        return TaskDtos.CommentResponse.builder()
                .id(c.getId())
                .taskId(c.getTask().getId())
                .user(toUserRef(c.getUser()))
                .parentCommentId(c.getParentComment() != null
                        ? c.getParentComment().getId() : null)
                .comment(c.isDeleted() ? "[deleted]" : c.getComment())
                .mentions(mentionRefs)
                .isEdited(c.getIsEdited())
                .replies(replies)
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .deleted(c.isDeleted())
                .build();
    }

    private TaskDtos.AttachmentResponse toAttachmentResponse(TaskAttachment a) {
        return TaskDtos.AttachmentResponse.builder()
                .id(a.getId())
                .taskId(a.getTask().getId())
                .uploadedBy(toUserRef(a.getUploadedBy()))
                .fileName(a.getFileName())
                .fileUrl(a.getFileUrl())
                .fileSize(a.getFileSize())
                .fileType(a.getFileType())
                .createdAt(a.getCreatedAt())
                .build();
    }
}