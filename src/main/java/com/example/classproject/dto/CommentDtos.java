package com.example.classproject.dto;

import com.example.classproject.domain.Comment;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class CommentDtos {

    public record CommentRequest(
            @NotBlank String content
    ) {
    }

    public record CommentResponse(
            Long id,
            String content,
            Long authorId,
            String authorNickname,
            LocalDateTime createdAt
    ) {
        public static CommentResponse from(Comment comment) {
            return new CommentResponse(
                    comment.getId(),
                    comment.getContent(),
                    comment.getAuthor().getId(),
                    comment.getAuthor().getNickname(),
                    comment.getCreatedAt()
            );
        }
    }
}
