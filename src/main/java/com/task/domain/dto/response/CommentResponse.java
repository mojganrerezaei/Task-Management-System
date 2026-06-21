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
public class CommentResponse {
    private Long id;
    @NotBlank
    private String content;
    private Long taskId;
    private Long authorId;
 private    String authorUsername;
  private   LocalDateTime createdAt;
}
