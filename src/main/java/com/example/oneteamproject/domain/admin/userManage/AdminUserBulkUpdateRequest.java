package com.example.oneteamproject.domain.admin.userManage;

import com.example.oneteamproject.domain.user.UserStatus;
import lombok.Getter;

import java.util.List;

@Getter
public class AdminUserBulkUpdateRequest {
    private List<Long> userIds;
    private UserStatus status;
}
