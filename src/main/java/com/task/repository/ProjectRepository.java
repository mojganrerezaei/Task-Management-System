package com.task.repository;


import com.task.domain.entity.Project;
import com.task.domain.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwner(User owner);

    // --- NEW: Check if a project with the exact name exists for the given user ---
    boolean existsByNameAndOwner(String name, User owner);

}
