package com.example.oneteamproject.domain.comment.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserCommentListDto {

    private Long commentId;
    private String userName;
    private String commentContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
