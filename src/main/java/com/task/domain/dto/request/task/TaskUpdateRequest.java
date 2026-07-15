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
public class TaskUpdateRequest {
    @NotBlank
    private    String title;
    private   String description;
    @NotNull
    private TaskStatus status;

    @NotNull
    private Long projectId;
    private LocalDateTime dueDate;


    private String priority;
    private Long assignedUserId;
    private Long reporterId;
    private Integer originalEstimate;
    private Integer timeSpent;
    private String component;
}
