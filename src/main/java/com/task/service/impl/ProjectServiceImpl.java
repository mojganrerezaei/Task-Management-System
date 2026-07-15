package com.task.service.impl;


import com.task.domain.dto.request.project.ProjectCreateRequest;
import com.task.domain.dto.request.project.ProjectUpdateRequest;
import com.task.domain.dto.response.ProjectResponse;
import com.task.domain.entity.Project;
import com.task.domain.entity.User;
import com.task.domain.mapper.ProjectMapper;
import com.task.exception.ResourceNotFoundException;
import com.task.repository.ProjectRepository;
import com.task.repository.UserRepository;
import com.task.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {


    private final ProjectRepository projectRepository;

    private final UserRepository userRepository;

/*    @Override
    @Transactional
    public ProjectResponse createProject(
            ProjectCreateRequest request
    ) {

        User owner = userRepository.findById(
                        request.getOwnerId()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Owner not found with id: "
                                        + request.getOwnerId()
                        )
                );

        Project project =
                ProjectMapper.toEntity(request);

        project.setOwner(owner);

        Project savedProject =
                projectRepository.save(project);

        return ProjectMapper.toResponse(
                savedProject
        );
    }*/

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {

        // 1. Find the owner first
        User owner = userRepository.findById(request.getOwnerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Owner not found with id: " + request.getOwnerId()
                        )
                );

        // --- 2. NEW: Business Logic Validation (Unique Project Name per Owner) ---
        boolean projectExists = projectRepository.existsByNameAndOwner(request.getName(), owner);
        if (projectExists) {
            // Note: You can replace IllegalArgumentException with your custom exception (e.g., DuplicateResourceException)
            // if you have a specific one mapped in your @RestControllerAdvice.
            throw new IllegalArgumentException(
                    "You already have a project named '" + request.getName() + "'. Please choose a different name."
            );
        }
        // -------------------------------------------------------------------------

        // 3. Map, Set Owner, and Save
        Project project = ProjectMapper.toEntity(request);
        project.setOwner(owner);

        Project savedProject = projectRepository.save(project);

        return ProjectMapper.toResponse(savedProject);
    }


    @Override
    @Transactional
    public ProjectResponse updateProject(
            Long projectId,
            ProjectUpdateRequest request
    ) {

        Project project =
                projectRepository.findById(projectId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found with id: "
                                                + projectId
                                )
                        );

        ProjectMapper.updateEntity(
                project,
                request
        );

        return ProjectMapper.toResponse(
                project
        );
    }

    @Override
    @Transactional
    public void deleteProject(
            Long projectId
    ) {

        Project project =
                projectRepository.findById(projectId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found with id: "
                                                + projectId
                                )
                        );

        projectRepository.delete(project);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProject(
            Long projectId
    ) {

        Project project =
                projectRepository.findById(projectId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found with id: "
                                                + projectId
                                )
                        );

        return ProjectMapper.toResponse(
                project
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {

        return projectRepository.findAll()
                .stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByOwner(
            Long ownerId
    ) {

        User owner =
                userRepository.findById(ownerId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Owner not found with id: "
                                                + ownerId
                                )
                        );

        return projectRepository
                .findByOwner(owner)
                .stream()
                .map(ProjectMapper::toResponse)
                .toList();
    }


}
