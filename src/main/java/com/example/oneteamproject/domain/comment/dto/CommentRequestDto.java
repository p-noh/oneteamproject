package com.example.oneteamproject.domain.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentRequestDto {

    @NotNull
    private Long postId;

    //@NotNull
    //private Long userId; //nickName 대신 userId 써야한다고 계속뜸

    @NotBlank
    private String commentContent;
}
