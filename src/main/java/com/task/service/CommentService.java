package com.task.service;

import com.task.domain.dto.request.comment.CommentCreateRequest;
import com.task.domain.dto.request.comment.CommentUpdateRequest;
import com.task.domain.dto.response.CommentResponse;

import java.util.List;
public interface CommentService {
    CommentResponse createComment(CommentCreateRequest request);
    CommentResponse updateComment(Long commentId, CommentUpdateRequest request);
    void deleteComment(Long commentId);
    CommentResponse getComment(Long commentId);
    List<CommentResponse> getCommentsByTask(Long taskId);
}

