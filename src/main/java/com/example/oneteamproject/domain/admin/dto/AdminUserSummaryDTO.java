package com.example.oneteamproject.domain.admin.dto;

import com.example.oneteamproject.domain.user.UserStatus;

import java.time.LocalDateTime;

public class AdminUserSummaryDTO {
    private Long id;
    private String email;
    private String userName;
    private String nickName;
    private LocalDateTime joinedAt;
    private UserStatus userStatus;
}
