package com.task.service.impl;



import com.task.domain.dto.request.task.TaskCreateRequest;
import com.task.domain.dto.request.task.TaskUpdateRequest;
import com.task.domain.dto.response.TaskResponse;
import com.task.domain.entity.Project;
import com.task.domain.entity.Task;
import com.task.domain.entity.User;
import com.task.domain.enums.TaskStatus;
import com.task.domain.mapper.TaskMapper;
import com.task.exception.BusinessException;
import com.task.exception.ResourceNotFoundException;
import com.task.repository.ProjectRepository;
import com.task.repository.TaskRepository;
import com.task.repository.UserRepository;
import com.task.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {


    private final TaskRepository taskRepository;

    private final ProjectRepository projectRepository;

    private final UserRepository userRepository;

    @Override
    @Transactional
    public TaskResponse createTask(TaskCreateRequest request) {
        validateDueDate(request.getDueDate());
        Project project = projectRepository
                .findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
        Task task = TaskMapper.toEntity(request);
        task.setProject(project);
        if (request.getAssignedUserId() != null) {
            User assignedUser = userRepository.findById(request.getAssignedUserId())
                            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getAssignedUserId()));
            task.setAssignedUser(assignedUser);
        }
        // FIXED: Add relational reporter binding logic for Jira People feature
        if (request.getReporterId() != null) {
            User reporter = userRepository.findById(request.getReporterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reporter not found with id: " + request.getReporterId()));
            task.setReporter(reporter);
        }
        Task savedTask = taskRepository.save(task);
        return TaskMapper.toResponse(savedTask);
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long taskId, TaskUpdateRequest request) {
        validateDueDate(request.getDueDate());
        Task task = taskRepository.findById(taskId).orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        Project project = projectRepository.findById(request.getProjectId()).orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
        TaskMapper.updateEntity(task, request);
        task.setProject(project);
        if (request.getAssignedUserId() != null) {
            User assignedUser = userRepository.findById(request.getAssignedUserId())
                            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getAssignedUserId()));
            task.setAssignedUser(assignedUser);
        } else {
            task.setAssignedUser(null);
        }
        //  FIXED: Update reporter association dynamically on task update
        if (request.getReporterId() != null) {
            User reporter = userRepository.findById(request.getReporterId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reporter not found with id: " + request.getReporterId()));
            task.setReporter(reporter);
        } else {
            task.setReporter(null);
        }
        //  FIXED: Explicitly call save to ensure Hibernate pushes priority/log-work updates downstream immediately
        Task updatedTask = taskRepository.save(task);
        return TaskMapper.toResponse(updatedTask);
    }

    @Override
    @Transactional
    public TaskResponse changeStatus(
            Long taskId,
            TaskStatus status
    ) {

        Task task =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Task not found with id: "
                                                + taskId
                                ));

        task.setStatus(status);

        return TaskMapper.toResponse(
                task
        );
    }

    @Override
    @Transactional
    public TaskResponse assignUser(
            Long taskId,
            Long userId
    ) {

        Task task =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Task not found with id: "
                                                + taskId
                                ));

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found with id: "
                                                + userId
                                ));

        task.setAssignedUser(user);

        return TaskMapper.toResponse(
                task
        );
    }

    @Override
    @Transactional
    public void deleteTask(
            Long taskId
    ) {

        Task task =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Task not found with id: "
                                                + taskId
                                ));

        taskRepository.delete(task);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTask(
            Long taskId
    ) {

        Task task =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Task not found with id: "
                                                + taskId
                                ));

        return TaskMapper.toResponse(
                task
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByProject(
            Long projectId
    ) {

        Project project =
                projectRepository.findById(projectId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found with id: "
                                                + projectId
                                ));

        return taskRepository
                .findByProject(project)
                .stream()
                .map(TaskMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByUser(
            Long userId
    ) {

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found with id: "
                                                + userId
                                ));

        return taskRepository
                .findByAssignedUser(user)
                .stream()
                .map(TaskMapper::toResponse)
                .toList();
    }

    private void validateDueDate(
            LocalDateTime dueDate
    ) {

        if (dueDate != null
                && dueDate.isBefore(
                LocalDateTime.now()
        )) {

            throw new BusinessException(
                    "Due date cannot be in the past"
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasksByStatus(
            TaskStatus status
    ) {

        return taskRepository
                .findByStatus(status)
                .stream()
                .map(TaskMapper::toResponse)
                .toList();
    }


}

