package com.task.domain.dto.request.task;

import com.task.domain.enums.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskCreateRequest {
    @NotBlank
 private    String title;
    private   String description;
    @NotNull
    private  TaskStatus status;
    private  LocalDateTime dueDate;
    @NotNull
    private  Long projectId;
    private  Long assignedUserId;

    private String priority; // LOW, MEDIUM, HIGH, CRITICAL
    private Long reporterId;
    private Integer originalEstimate;
    private Integer timeSpent;
    private String component;

}
