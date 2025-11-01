package com.example.oneteamproject.domain.admin.userManage;

import com.example.oneteamproject.domain.user.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
// 유저 상세 조회용
public class AdminUserDetailDTO {
    private Long id;

    private String email;
    private String userName;
    private String nickName;

    private UserStatus userStatus;

    private LocalDate birthDate;

    private String profileThumbUrl;

    private LocalDate joinedAt;
    private LocalDate lastLoginAt;

    //private Long countPosts;
    //private Long countComments;
}