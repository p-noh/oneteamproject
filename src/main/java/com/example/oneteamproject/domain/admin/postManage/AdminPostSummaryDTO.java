package com.example.oneteamproject.domain.admin.postManage;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AdminPostSummaryDTO {
    private Long postId;
    private Long boardId;
    private String boardName;
    private Long userId;
    private String nickName;
    private String title;
    private Integer rating;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt; // 관리자 목록에서 삭제 여부 확인용
}