package com.task.service;

import com.task.domain.dto.request.task.TaskCreateRequest;
import com.task.domain.dto.request.task.TaskUpdateRequest;
import com.task.domain.dto.response.TaskResponse;
import com.task.domain.enums.TaskStatus;

import java.util.List;
public interface TaskService {
    TaskResponse createTask(TaskCreateRequest request);
    TaskResponse updateTask(Long taskId, TaskUpdateRequest request);
    TaskResponse changeStatus(Long taskId, TaskStatus status);
    TaskResponse assignUser(Long taskId, Long userId);
    void deleteTask(Long taskId);
    TaskResponse getTask(Long taskId);
    List<TaskResponse> getTasksByProject(Long projectId);
    List<TaskResponse> getTasksByUser(Long userId);
    List<TaskResponse> getTasksByStatus(TaskStatus status);
}
