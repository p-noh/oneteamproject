package com.example.oneteamproject.domain.user.dto;

import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserProfileUpdateRequest {
    @NotBlank(message = "닉네임은 필수입니다.")
    private String nickName;

    // 프로필 이미지는 null일 수 있음 (이미 있다가 null로 수정하면 -> 삭제 요청)
    private String profileImage;

    private SkinType skinType;
    private Gender gender;
}
