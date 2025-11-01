package com.example.oneteamproject.domain.admin.userManage;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class AdminUserPostDTO {
    private Long postId;
    private String title;
    private String boardName;
    private LocalDate createdAt;
    private LocalDate deletedAt;
}
