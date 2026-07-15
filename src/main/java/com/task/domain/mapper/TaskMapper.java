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
        response.setPriority(task.getPriority() != null ? task.getPriority().name() : "MEDIUM");
        if (task.getReporter() != null) {
            response.setReporterId(task.getReporter().getId());
            response.setReporterName(task.getReporter().getUsername());
        }
        response.setOriginalEstimate(task.getOriginalEstimate());
        response.setTimeSpent(task.getTimeSpent());
        response.setComponent(task.getComponent());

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
 /*   public static Task toEntity(
            TaskCreateRequest request
    ) {

        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());

        return task;
    }*/
 public static Task toEntity(TaskCreateRequest request) {
     Task task = new Task();
     task.setTitle(request.getTitle());
     task.setDescription(request.getDescription());
     task.setStatus(request.getStatus());
     task.setDueDate(request.getDueDate());

// Adding new Jira fields during creation:
     task.setPriority(request.getPriority() != null ? com.task.domain.enums.TaskPriority.valueOf(request.getPriority().toUpperCase()) : com.task.domain.enums.TaskPriority.MEDIUM);
     task.setOriginalEstimate(request.getOriginalEstimate() != null ? request.getOriginalEstimate() : 0);
     task.setTimeSpent(request.getTimeSpent() != null ? request.getTimeSpent() : 0);
     task.setComponent(request.getComponent());
// Note: Setting the full Reporter, Project, and AssignedUser objects must be done in the Service layer because they require a Repository.

     return task;
 }

   /* public static void updateEntity(
            Task task,
            TaskUpdateRequest request
    ) {

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
    }*/
   public static void updateEntity(Task task, TaskUpdateRequest request) {
       task.setTitle(request.getTitle());
       task.setDescription(request.getDescription());
       task.setStatus(request.getStatus());
       task.setDueDate(request.getDueDate());

//  Adding new Jira fields during the update:
       if (request.getPriority() != null) {
           task.setPriority(com.task.domain.enums.TaskPriority.valueOf(request.getPriority().toUpperCase()));
       }
       if (request.getOriginalEstimate() != null) {
           task.setOriginalEstimate(request.getOriginalEstimate());
       }
       if (request.getTimeSpent() != null) {
           task.setTimeSpent(request.getTimeSpent());
       }
       task.setComponent(request.getComponent());
// Note: Changing AssignedUser and Reporter based on new IDs must be done in the Service layer.
   }


    public static List<TaskResponse> toResponseList(List<Task> tasks){
        return tasks.stream()
                .map(TaskMapper::toResponse)
                .toList();
    }

}

