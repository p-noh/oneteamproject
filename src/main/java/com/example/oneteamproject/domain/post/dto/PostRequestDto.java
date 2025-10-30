package com.example.oneteamproject.domain.post.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor @AllArgsConstructor
public class PostRequestDto {

    @NotNull(message = "게시판명을 입력해주세요.")
    private Long boardId;

    @NotBlank(message = "제목을 입력해주세요.")
    private String title;

    @NotBlank(message = "내용을 입력해주세요.")
    private String content;

    //@NotBlank(message = "제품명을 입력해주세요.")
    private String productName;

    //@NotBlank(message = "브랜드명을 입력해주세요.")
    private String productBrand;

    @Min(0) @Max(5)
    private Integer rating;

    //private List<MultipartFile> images;
}
