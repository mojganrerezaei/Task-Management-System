package com.task.domain.dto.response;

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
public class ProjectResponse {
    private Long id;
    @NotBlank
    private String name;
    private String description;
    private Long ownerId;
    private String ownerUsername;
    // --- NEW: Added createdAt field to send date to frontend ---
    private LocalDateTime createdAt;

}
