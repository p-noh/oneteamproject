package com.example.oneteamproject.domain.post.dto;


import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.user.SkinType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostDetailDto {

    private Long id;
    private String nickName;
    private String title;
    private String content;
    private String productName;
    private String productBrand;
    private Integer rating;
    private SkinType skinType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<CommentResponseDto> comments;

}
