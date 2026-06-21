package com.task.service.impl;


import com.task.domain.dto.request.comment.CommentCreateRequest;
import com.task.domain.dto.request.comment.CommentUpdateRequest;
import com.task.domain.dto.response.CommentResponse;
import com.task.domain.entity.Comment;
import com.task.domain.entity.Task;
import com.task.domain.entity.User;
import com.task.domain.mapper.CommentMapper;
import com.task.exception.ResourceNotFoundException;
import com.task.exception.UnauthorizedException;
import com.task.repository.CommentRepository;
import com.task.repository.TaskRepository;
import com.task.repository.UserRepository;
import com.task.security.UserPrincipal;
import com.task.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl
        implements CommentService {

    private final CommentRepository commentRepository;

    private final TaskRepository taskRepository;

    private final UserRepository userRepository;

    @Override
    @Transactional
    public CommentResponse createComment(
            CommentCreateRequest request
    ) {

        Task task =
                taskRepository.findById(
                                request.getTaskId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Task not found with id: "
                                                + request.getTaskId()
                                ));

        User author =
                getCurrentUserEntity();

        Comment comment =
                CommentMapper.toEntity(request);

        comment.setTask(task);

        comment.setAuthor(author);

        Comment savedComment =
                commentRepository.save(comment);

        return CommentMapper.toResponse(
                savedComment
        );
    }

    @Override
    @Transactional
    public CommentResponse updateComment(
            Long commentId,
            CommentUpdateRequest request
    ) {

        Comment comment =
                commentRepository.findById(commentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Comment not found with id: "
                                                + commentId
                                ));

        CommentMapper.updateEntity(
                comment,
                request
        );

        return CommentMapper.toResponse(
                comment
        );
    }

    @Override
    @Transactional
    public void deleteComment(
            Long commentId
    ) {

        Comment comment =
                commentRepository.findById(commentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Comment not found with id: "
                                                + commentId
                                ));

        commentRepository.delete(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public CommentResponse getComment(
            Long commentId
    ) {

        Comment comment =
                commentRepository.findById(commentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Comment not found with id: "
                                                + commentId
                                ));

        return CommentMapper.toResponse(
                comment
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getCommentsByTask(
            Long taskId
    ) {

        Task task =
                taskRepository.findById(taskId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Task not found with id: "
                                                + taskId
                                ));

        return commentRepository
                .findByTask(task)
                .stream()
                .map(CommentMapper::toResponse)
                .toList();
    }

    private User getCurrentUserEntity() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null) {

            throw new UnauthorizedException(
                    "User is not authenticated"
            );
        }

        Object principal =
                authentication.getPrincipal();

        if (!(principal instanceof UserPrincipal userPrincipal)) {

            throw new UnauthorizedException(
                    "User is not authenticated"
            );
        }

        return userRepository.findByUsername(
                        userPrincipal.getUsername()
                )
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Authenticated user not found"
                        ));
    }


}
