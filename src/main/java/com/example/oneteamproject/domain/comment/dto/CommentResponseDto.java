package com.example.oneteamproject.domain.comment.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponseDto {

    private Long id;
    private Long postId;
    private String nickName;
    private String commentContent;
    private LocalDateTime createdAt;
    private boolean isOwner; // 본인 댓글 여부 (삭제/수정 권한)
}
