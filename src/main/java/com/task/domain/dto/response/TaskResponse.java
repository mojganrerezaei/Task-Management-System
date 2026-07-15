package com.task.domain.dto.response;

import com.task.domain.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskResponse {
    private Long id;
    @NotBlank
    private String title;
    private String description;
    private TaskStatus status;
    private LocalDateTime dueDate;
    private Long projectId;
    private   String projectName;
    private Long assignedUserId;
    private String assignedUsername;

    private String priority;
    private String reporterName;
    private Long reporterId;
    private Integer originalEstimate;
    private Integer timeSpent;
    private String component;
}
