package com.task.repository;


import com.task.domain.entity.Project;
import com.task.domain.entity.Task;
import com.task.domain.entity.User;
import com.task.domain.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProject(Project project);
    List<Task> findByAssignedUser(User user);
    List<Task> findByStatus(TaskStatus status);
    //  If you need to optimize the performance of the load board, replace findByProject with this method:
    @Query("SELECT t FROM Task t LEFT JOIN FETCH t.assignedUser LEFT JOIN FETCH t.reporter WHERE t.project = :project")
    List<Task> findByProjectWithUsers(@Param("project") Project project);
}