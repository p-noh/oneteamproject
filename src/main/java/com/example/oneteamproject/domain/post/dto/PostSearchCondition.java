package com.example.oneteamproject.domain.post.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter @Setter
public class PostSearchCondition {
    String searchType;
    String keyword;
    String rating;
    String sort;
    private Long boardId;
}
