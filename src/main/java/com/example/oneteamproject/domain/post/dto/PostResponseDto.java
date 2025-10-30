package com.example.oneteamproject.domain.post.dto;

import com.example.oneteamproject.domain.post.entity.PostImage;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor@AllArgsConstructor
public class PostResponseDto {

    private Long id;
    private String nickName;
    private Long boardId;
    private String title;
    private String content;
    private String productName;
    private String productBrand;
    private Integer rating;
    private List<PostImage> images;
    private LocalDateTime createdAt;
}
