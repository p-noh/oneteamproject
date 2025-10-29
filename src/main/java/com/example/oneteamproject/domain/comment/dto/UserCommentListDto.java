package com.example.oneteamproject.domain.comment.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCommentListDto {
    private Long commentId;
    private String commentContent;
    private String postTitle;
    private LocalDateTime createdAt;
}

