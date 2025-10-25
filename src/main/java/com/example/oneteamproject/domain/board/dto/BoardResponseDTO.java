package com.example.oneteamproject.domain.board.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class BoardResponseDTO {
    private Long boardId;
    private String boardName;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
}
