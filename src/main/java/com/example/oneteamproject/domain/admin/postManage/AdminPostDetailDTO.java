package com.example.oneteamproject.domain.admin.postManage;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class AdminPostDetailDTO {
    private Long postId;
    private Long boardId;
    private String boardName;
    private Long userId;
    private String nickName;
    private String title;
    private String content;
    private String productName;
    private String productBrand;
    private Integer rating;
    private List<String> images;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
}
