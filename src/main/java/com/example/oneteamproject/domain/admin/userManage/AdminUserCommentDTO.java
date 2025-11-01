package com.example.oneteamproject.domain.admin.userManage;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class AdminUserCommentDTO {
    private Long commentId;
    private String boardName;
    private String postTitle;
    private String content;
    private LocalDate createdAt;
    private LocalDate deletedAt;
}
