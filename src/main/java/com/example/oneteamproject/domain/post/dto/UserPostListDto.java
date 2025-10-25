package com.example.oneteamproject.domain.post.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserPostListDto {
    private Long id;
    private String title;
    private Integer rating;
    private String boardName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
