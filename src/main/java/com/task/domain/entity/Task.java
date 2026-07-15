package com.task.domain.entity;

import com.task.domain.enums.TaskPriority;
import com.task.domain.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "tasks")
public class Task extends BaseEntity {

    @Column(nullable = false, length = 300)
    private String title;

    @Column(length = 3000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TaskStatus status;

    private LocalDateTime dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;

    // --- New fields for Jira features ---

    // 1. Priority
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, columnDefinition = "VARCHAR(50) DEFAULT 'MEDIUM'")
    private TaskPriority priority = TaskPriority.MEDIUM; // Default MEDIUM

    // 2. People (Assignee probably already exists, we'll add Reporter)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reporter_id")
    private User reporter;

    // 3. Log Work (in minutes or hours - integer)
    @Column(name = "original_estimate", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer originalEstimate = 0; // Original estimated time

    @Column(name = "time_spent", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer timeSpent = 0; // Actual time spent

    // 4. Details (e.g. component field or tag)
    @Column(name = "component")
    private String component;


}
