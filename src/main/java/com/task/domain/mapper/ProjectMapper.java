package com.task.domain.mapper;


import com.task.domain.dto.request.project.ProjectCreateRequest;
import com.task.domain.dto.request.project.ProjectUpdateRequest;
import com.task.domain.dto.response.ProjectResponse;
import com.task.domain.dto.response.UserResponse;
import com.task.domain.entity.Project;
import com.task.domain.entity.User;

import java.util.List;

public final class ProjectMapper {
    private ProjectMapper() {
    }
    public static ProjectResponse toResponse(Project project) {
        if (project == null) {
            return null;
        }
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        // --- NEW: Map the creation date from entity to response ---
        response.setCreatedAt(project.getCreatedAt());
        if (project.getOwner() != null) {
            response.setOwnerId(project.getOwner().getId());
            response.setOwnerUsername(
                    project.getOwner().getUsername()
            );
        }
        return response;
    }
    public static Project toEntity(
            ProjectCreateRequest request
    ) {
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        return project;
    }
    public static void updateEntity(
            Project project,
            ProjectUpdateRequest request
    ) {
        project.setName(request.getName());
        project.setDescription(request.getDescription());
    }

    public static List<ProjectResponse> toResponseList(List<Project> projects){
        return projects.stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

}


