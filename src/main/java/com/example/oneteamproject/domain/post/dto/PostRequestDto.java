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

    @NotNull
    private Long boardId;

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    @NotBlank
    private String productName;

    @NotBlank
    private String productBrand;

    @Min(0) @Max(5)
    private Integer rating;

    private List<MultipartFile> images;
}
