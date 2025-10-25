package com.example.oneteamproject.domain.post.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AdminPostListDto {
    private Long id;
    private String title;
    private String nickName;
    private String boardName;
    private Integer rating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
