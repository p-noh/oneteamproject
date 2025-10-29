package com.example.oneteamproject.domain.user.dto;

import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class UserProfileUpdateRequest {
    @NotBlank(message = "닉네임은 필수입니다.")
    private String nickName;

    // 프로필 이미지는 null일 수 있음 (이미 있다가 null로 수정하면 -> 삭제 요청)
    private String profileImage;

    private SkinType skinType;
    private Gender gender;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past(message = "생일은 오늘보다 이전 날짜여야 합니다.")
    private LocalDate birthDate;
}
