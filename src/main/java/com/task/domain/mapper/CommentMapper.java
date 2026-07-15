package com.task.domain.mapper;


import com.task.domain.dto.request.comment.CommentCreateRequest;
import com.task.domain.dto.request.comment.CommentUpdateRequest;
import com.task.domain.dto.response.CommentResponse;
import com.task.domain.entity.Comment;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;

public final class CommentMapper {
    private CommentMapper() {
    }
    public static CommentResponse toResponse(
            Comment comment
    ) {
        if (comment == null) {
            return null;
        }
        CommentResponse response =
                new CommentResponse();
        response.setId(comment.getId());
        response.setContent(comment.getContent());
        if (comment.getTask() != null) {
            response.setTaskId(
                    comment.getTask().getId()
            );
        }
        if (comment.getAuthor() != null) {
            response.setAuthorId(
                    comment.getAuthor().getId()
            );
            response.setAuthorUsername(
                    comment.getAuthor().getUsername()
            );
        }
        response.setCreatedAt(
                comment.getCreatedAt()
        );
        return response;
    }
    public static Comment toEntity(
            CommentCreateRequest request
    ) {
        Comment comment = new Comment();

        comment.setContent(
                request.getContent()
        );
        return comment;
    }
    public static void updateEntity(
            Comment comment,
            CommentUpdateRequest request
    ) {
        comment.setContent(
                request.getContent()
        );
    }

    public static List<CommentResponse> toResponseComment(List<Comment> comments){
        return comments.stream()
                .map(CommentMapper::toResponse)
                .toList();
    }
}


