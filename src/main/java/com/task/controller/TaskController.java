package com.task.controller;



import com.task.domain.dto.request.task.TaskCreateRequest;
import com.task.domain.dto.request.task.TaskUpdateRequest;
import com.task.domain.dto.response.TaskResponse;
import com.task.domain.enums.TaskStatus;
import com.task.payload.ApiResponse;
import com.task.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
@Tag(name = "Task Management", description = "APIs for managing tasks with workflow and assignment")
public class TaskController {

    private final TaskService taskService;

    // =========================
    // CREATE TASK
    // =========================
    @PostMapping("/create-task")
    @Operation(summary = "Create new task")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @Valid @RequestBody TaskCreateRequest request
    ) {
        TaskResponse response = taskService.createTask(request);

        return ResponseEntity.ok(
                ApiResponse.success("Task created successfully", response)
        );
    }

    // =========================
    // UPDATE TASK
    // =========================
    @PutMapping("/update-task/{taskId}")
    @Operation(summary = "Update task")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Task updated successfully",
                        taskService.updateTask(taskId, request)
                )
        );
    }

    // =========================
    // CHANGE STATUS (WORKFLOW)
    // =========================
    @PatchMapping("/change-status/{taskId}/status")
    @Operation(summary = "Change task status (Workflow)")
    public ResponseEntity<ApiResponse<TaskResponse>> changeStatus(
            @PathVariable Long taskId,
            @RequestParam TaskStatus status
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Task status updated successfully",
                        taskService.changeStatus(taskId, status)
                )
        );
    }

    // =========================
    // ASSIGN USER
    // =========================
    @PatchMapping("/assign-user/{taskId}/assign/{userId}")
    @Operation(summary = "Assign user to task")
    public ResponseEntity<ApiResponse<TaskResponse>> assignUser(
            @PathVariable Long taskId,
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "User assigned to task successfully",
                        taskService.assignUser(taskId, userId)
                )
        );
    }

    // =========================
    // DELETE TASK
    // =========================
    @DeleteMapping("/delete-task/{taskId}")
    @PreAuthorize("hasRole('ADMIN')") // --- NEW: Strictly secure task deletion to administrators only ---
    @Operation(summary = "Delete task")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @PathVariable Long taskId
    ) {
        taskService.deleteTask(taskId);

        return ResponseEntity.ok(
                ApiResponse.success("Task deleted successfully", null)
        );
    }

    // =========================
    // GET TASK BY ID
    // =========================
    @GetMapping("/get-task/{taskId}")
    @Operation(summary = "Get task by id")
    public ResponseEntity<ApiResponse<TaskResponse>> getTask(
            @PathVariable Long taskId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(taskService.getTask(taskId))
        );
    }

    // =========================
    // GET BY PROJECT
    // =========================
    @GetMapping("/get-tasks-by-project/{projectId}")
    @Operation(summary = "Get tasks by project")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByProject(
            @PathVariable Long projectId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(taskService.getTasksByProject(projectId))
        );
    }

    // =========================
    // GET BY USER
    // =========================
    @GetMapping("/get-tasks-by-user/{userId}")
    @Operation(summary = "Get tasks by user")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByUser(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(taskService.getTasksByUser(userId))
        );
    }

    // =========================
    // GET BY STATUS (REPOSITORY METHOD YOU HAD)
    // =========================
    @GetMapping("/get-tasks-by-status")
    @Operation(summary = "Get tasks by status")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getTasksByStatus(
            @RequestParam TaskStatus status
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(taskService.getTasksByStatus(status))
        );
    }
}
