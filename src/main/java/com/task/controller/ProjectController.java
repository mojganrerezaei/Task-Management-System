package com.task.controller;


import com.task.domain.dto.request.project.ProjectCreateRequest;
import com.task.domain.dto.request.project.ProjectUpdateRequest;
import com.task.domain.dto.response.ProjectResponse;
import com.task.payload.ApiResponse;
import com.task.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
@Tag(name = "Project Management", description = "APIs for managing projects")
public class ProjectController {

    private final ProjectService projectService;

    // =========================
    // CREATE PROJECT
    // =========================
    @PostMapping("/create-project")
    @PreAuthorize("hasRole('ADMIN')") // --- NEW: Only ADMIN can spin up new projects ---
    @Operation(summary = "Create new project")
    public ResponseEntity<ApiResponse<ProjectResponse>> createProject(
            @Valid @RequestBody ProjectCreateRequest request
    ) {
        ProjectResponse response = projectService.createProject(request);

        return ResponseEntity.ok(
                ApiResponse.success("Project created successfully", response)
        );
    }

    // =========================
    // UPDATE PROJECT
    // =========================
    @PutMapping("/update-project/{projectId}")
    @PreAuthorize("hasRole('ADMIN')") // --- NEW: Only ADMIN can modify project meta data ---
    @Operation(summary = "Update project")
    public ResponseEntity<ApiResponse<ProjectResponse>> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectUpdateRequest request
    ) {
        ProjectResponse response = projectService.updateProject(projectId, request);

        return ResponseEntity.ok(
                ApiResponse.success("Project updated successfully", response)
        );
    }

    // =========================
    // DELETE PROJECT
    // =========================
    @DeleteMapping("/delete-project/{projectId}")
    @PreAuthorize("hasRole('ADMIN')") // --- NEW: Only ADMIN can completely drop a project ---
    @Operation(summary = "Delete project")
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @PathVariable Long projectId
    ) {
        projectService.deleteProject(projectId);

        return ResponseEntity.ok(
                ApiResponse.success("Project deleted successfully", null)
        );
    }

    // =========================
    // GET PROJECT BY ID
    // =========================
    @GetMapping("/get-project/{projectId}")
    @Operation(summary = "Get project by id")
    public ResponseEntity<ApiResponse<ProjectResponse>> getProject(
            @PathVariable Long projectId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(projectService.getProject(projectId))
        );
    }

    // =========================
    // GET ALL PROJECTS
    // =========================
    @GetMapping("/get-all-projects")
    @Operation(summary = "Get all projects")
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> getAllProjects() {
        return ResponseEntity.ok(
                ApiResponse.success(projectService.getAllProjects())
        );
    }

    // =========================
    // GET PROJECTS BY OWNER
    // =========================
    @GetMapping("/get-projects-by-owner/{ownerId}")
    @Operation(summary = "Get projects by owner")
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> getProjectsByOwner(
            @PathVariable Long ownerId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(projectService.getProjectsByOwner(ownerId))
        );
    }
}
