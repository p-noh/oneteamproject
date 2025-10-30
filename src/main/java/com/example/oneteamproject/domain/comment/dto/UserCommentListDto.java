package com.example.oneteamproject.domain.comment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCommentListDto {
    private Long commentId;
    private Long postId;            // 🔹 게시글 상세 링크용 (템플릿에서 c.postId 사용)
    private String postTitle;
    private String commentContent;
    private LocalDateTime createdAt;
}
