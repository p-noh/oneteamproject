package com.example.oneteamproject.domain.post.dto;


import com.example.oneteamproject.domain.comment.dto.CommentResponseDto;
import com.example.oneteamproject.domain.post.entity.PostImage;
import com.example.oneteamproject.domain.user.SkinType;
import com.example.oneteamproject.domain.user.entity.User;
import lombok.*;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostDetailDto {

    private Long id;
    private User user;
    private String nickName;
    private String title;
    private String content;
    private String productName;
    private String productBrand;
    private Integer rating;
    private SkinType skinType;
    private List<PostImage> images;
    private LocalDateTime createdAt;

    private List<CommentResponseDto> comments;

}
