package com.example.oneteamproject.domain.post.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class PostRequestDto {

    private Long boardId;
    private String title;
    private String content;
    private String productName;
    private String productBrand;
    private Integer rating;
    private MultipartFile[] images;
}
