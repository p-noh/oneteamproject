package com.example.oneteamproject.domain.admin.commentManage;


import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
@Builder
@Getter
public class AdminCommentSummaryDTO {
    private Long id;
    private Long postId;
    private Long userId;
    private String postTitle;    // ✅ 게시글 제목
    private String boardName;    // ✅ 게시판 이름
    private String nickName;
    private String commentContent;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
}
