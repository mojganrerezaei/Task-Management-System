package com.task.domain.mapper;

import com.task.domain.dto.request.task.TaskCreateRequest;
import com.task.domain.dto.request.task.TaskUpdateRequest;
import com.task.domain.dto.response.TaskResponse;
import com.task.domain.dto.response.UserResponse;
import com.task.domain.entity.Task;
import com.task.domain.entity.User;

import java.util.List;

public final class TaskMapper {
    private TaskMapper() {
    }
    public static TaskResponse toResponse(Task task) {

        if (task == null) {
            return null;
        }

        TaskResponse response = new TaskResponse();

        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setDueDate(task.getDueDate());

        if (task.getProject() != null) {

            response.setProjectId(
                    task.getProject().getId()
            );

            response.setProjectName(
                    task.getProject().getName()
            );
        }

        if (task.getAssignedUser() != null) {

            response.setAssignedUserId(
                    task.getAssignedUser().getId()
            );

            response.setAssignedUsername(
                    task.getAssignedUser().getUsername()
            );
        }

        return response;
    }
    public static Task toEntity(
            TaskCreateRequest request
    ) {

        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());

        return task;
    }
    public static void updateEntity(
            Task task,
            TaskUpdateRequest request
    ) {

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
    }

    public static List<TaskResponse> toResponseList(List<Task> tasks){
        return tasks.stream()
                .map(TaskMapper::toResponse)
                .toList();
    }

}

