package com.example.oneteamproject.domain.board.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class BoardRequestDTO {
    @NotBlank(message = "게시판 이름은 필수입니다.")
    private String boardName;
}
