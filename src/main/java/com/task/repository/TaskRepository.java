package com.task.repository;


import com.task.domain.entity.Project;
import com.task.domain.entity.Task;
import com.task.domain.entity.User;
import com.task.domain.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProject(Project project);
    List<Task> findByAssignedUser(User user);
    List<Task> findByStatus(TaskStatus status);
}