package com.example.oneteamproject.domain.admin.userManage;

import com.example.oneteamproject.domain.user.UserStatus;
import lombok.*;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
// 유저 상태 변경용
public class AdminUserRequestDTO {
    private Long id;
    private UserStatus userStatus; //ACTIVE,SUSPENDED,WITHDRAWN
    //private Role role;
}
