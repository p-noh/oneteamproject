package com.example.oneteamproject.domain.comment.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentRequestDTO {

    private Long postId;
    private String commentContent;
}
