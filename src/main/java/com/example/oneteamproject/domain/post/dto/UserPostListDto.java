package com.example.oneteamproject.domain.post.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPostListDto {
    private Long postId;
    private String title;
    private String boardName;
    private LocalDateTime createdAt;
    private Integer rating; // Double로 수정해야 하지 않나?
}
