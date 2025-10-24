package com.example.oneteamproject.domain.comment.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AdminCommentListDTO {
    private Long commentId;
    private String Title;
    private String commentContent;
    private Long userId;
    private String userName;
    private String nickName;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
}
