package com.example.oneteamproject.domain.comment.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CommentDto {

    private Long id;
    private String nickName;
    private String commentContent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
