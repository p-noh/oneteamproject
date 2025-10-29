package com.example.oneteamproject.domain.board.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor
public class BoardRequestDTO {
    @NotBlank(message = "게시판 이름은 필수입니다.")
    private String boardName;
}
