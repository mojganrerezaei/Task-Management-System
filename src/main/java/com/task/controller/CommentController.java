package com.task.controller;



import com.task.domain.dto.request.comment.CommentCreateRequest;
import com.task.domain.dto.request.comment.CommentUpdateRequest;
import com.task.domain.dto.response.CommentResponse;
import com.task.payload.ApiResponse;
import com.task.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
@Tag(name = "Comment Management", description = "APIs for managing comments")
public class CommentController {

    private final CommentService commentService;

    // =========================
    // CREATE COMMENT
    // =========================
    @PostMapping("/create-comment")
    @Operation(summary = "Create new comment")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @Valid @RequestBody CommentCreateRequest request
    ) {
        CommentResponse response = commentService.createComment(request);

        return ResponseEntity.ok(
                ApiResponse.success("Comment created successfully", response)
        );
    }

    // =========================
    // UPDATE COMMENT
    // =========================
    @PutMapping("/update-comment/{commentId}")
    @Operation(summary = "Update existing comment")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest request
    ) {
        CommentResponse response = commentService.updateComment(commentId, request);

        return ResponseEntity.ok(
                ApiResponse.success("Comment updated successfully", response)
        );
    }

    // =========================
    // DELETE COMMENT
    // =========================
    @DeleteMapping("/delete-comment/{commentId}")
    @Operation(summary = "Delete comment")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long commentId
    ) {
        commentService.deleteComment(commentId);

        return ResponseEntity.ok(
                ApiResponse.success("Comment deleted successfully", null)
        );
    }

    // =========================
    // GET COMMENT BY ID
    // =========================
    @GetMapping("/get-comment/{commentId}")
    @Operation(summary = "Get comment by id")
    public ResponseEntity<ApiResponse<CommentResponse>> getComment(
            @PathVariable Long commentId
    ) {
        CommentResponse response = commentService.getComment(commentId);

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }

    // =========================
    // GET COMMENTS BY TASK
    // =========================
    @GetMapping("/get-comments-by-task/{taskId}")
    @Operation(summary = "Get comments by task id")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getCommentsByTask(
            @PathVariable Long taskId
    ) {
        List<CommentResponse> response = commentService.getCommentsByTask(taskId);

        return ResponseEntity.ok(
                ApiResponse.success(response)
        );
    }
}
