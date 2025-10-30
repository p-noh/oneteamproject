package com.example.oneteamproject.domain.user.dto;

import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class UserProfileUpdateRequest {
    @NotBlank(message = "닉네임은 필수입니다.")
    private String nickName;

    @Size(max = 255, message = "프로필 이미지 경로가 너무 깁니다.")
    private String profileImage;

    private SkinType skinType;
    private Gender gender;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past(message = "생일은 오늘보다 이전 날짜여야 합니다.")
    private LocalDate birthDate;

    public boolean hasProfileImageUrl() {
        return this.profileImage != null && !this.profileImage.isBlank();
    }
}
