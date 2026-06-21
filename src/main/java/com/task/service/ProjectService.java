package com.task.service;

import com.task.domain.dto.request.project.ProjectCreateRequest;
import com.task.domain.dto.request.project.ProjectUpdateRequest;
import com.task.domain.dto.response.ProjectResponse;

import java.util.List;
public interface ProjectService {
    ProjectResponse createProject(ProjectCreateRequest request);
    ProjectResponse updateProject(Long projectId, ProjectUpdateRequest request);
    void deleteProject(Long projectId);
    ProjectResponse getProject(Long projectId);
    List<ProjectResponse> getAllProjects();
    List<ProjectResponse> getProjectsByOwner(Long ownerId);
}



