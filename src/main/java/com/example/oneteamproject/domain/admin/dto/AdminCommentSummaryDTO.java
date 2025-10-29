package com.example.oneteamproject.domain.admin.dto;


import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AdminCommentSummaryDTO {
    private Long id;
    private Long postId;
    private Long userId;
    private String nickName;
    private String commentContent;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
}