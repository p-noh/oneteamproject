package com.example.oneteamproject.domain.post.dto;

import com.example.oneteamproject.domain.comment.dto.CommentDto;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class PostDetailDto {

    private Long id;
    private String nickName;
    private String title;
    private String Content;
    private String productName;
    private Integer rating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<CommentDto> comments;

}
