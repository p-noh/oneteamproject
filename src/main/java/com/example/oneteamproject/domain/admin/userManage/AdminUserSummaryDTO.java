package com.example.oneteamproject.domain.admin.userManage;

import com.example.oneteamproject.domain.user.UserStatus;
import lombok.*;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
// 회원 관리 페이지 리스트용
public class AdminUserSummaryDTO {
    private Long id;
    private String email;
    private String userName;
    private String nickName;
    private UserStatus userStatus;
    private LocalDate joinedAt;
    private LocalDate lastLoginAt;
}
