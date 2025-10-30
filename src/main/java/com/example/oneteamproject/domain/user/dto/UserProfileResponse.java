package com.example.oneteamproject.domain.user.dto;


import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse { // 내 프로필 조회 응답 dto, entity <-> dto 변환에는 mapper에서
    private Long id;
    private String email;
    private String userName;
    private String nickName;
    private LocalDate birthDate;
    private Gender gender;
    private SkinType skinType;
    private String profileImage;
    private String profileThumbUrl;
    //private LocalDateTime joinDate;
    // private LocalDate joinedAt;
}
