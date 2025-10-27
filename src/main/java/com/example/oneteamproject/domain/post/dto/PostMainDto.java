package com.example.oneteamproject.domain.post.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostMainDto {

    private Long id;
    private String title;
    private String nickName;
    private Integer rating;
    private LocalDateTime createdAt;
}
