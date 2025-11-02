package com.example.oneteamproject.domain.board.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class BoardResponseDTO {
    private Long boardId;
    private String boardName;
    private LocalDate createdAt;
    private LocalDate deletedAt;
}
