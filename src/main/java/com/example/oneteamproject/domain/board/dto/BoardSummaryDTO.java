package com.example.oneteamproject.domain.board.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BoardSummaryDTO {
    private Long boardId;
    private String boardName;
}