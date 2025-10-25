package com.example.oneteamproject.domain.post.dto;

import com.example.oneteamproject.domain.comment.dto.CommentDto;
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
    private String Content;
    private String productName;
    private String productBrand;
    private Integer rating;
    private SkinType skinType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<CommentDto> comments;

}
