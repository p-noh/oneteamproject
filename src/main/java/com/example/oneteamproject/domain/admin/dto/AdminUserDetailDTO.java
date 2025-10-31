package com.example.oneteamproject.domain.admin.dto;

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
public class AdminUserDetailDTO {
    private Long id;
    private String email;
    private String userName;
    private String nickName;
    private LocalDate birthDate;
    private Gender gender;
    private SkinType skinType;
    private String profileImage;
    private String profileThumbUrl;
    private LocalDateTime joinedAt;
    private LocalDateTime lastLoginAt;
}