package com.example.oneteamproject.domain.post.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostRequestDTO {

    private Long boardId;
    private String title;
    private String Content;
    private String productName;
    private String productBrand;
    private Integer rating;
}
