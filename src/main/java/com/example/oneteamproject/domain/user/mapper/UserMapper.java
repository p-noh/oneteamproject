package com.example.oneteamproject.domain.user.mapper;

import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserRegisterRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import com.example.oneteamproject.domain.user.entity.User;
import org.mapstruct.*;

// UserMapper는 User가 BaseTimeEntity를 상속하는 것을 인지해야 합니다.
import com.example.oneteamproject.global.common.BaseTimeEntity;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

   //UserRegisterRequest DTO -> User 엔티티
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true) // 서비스에서 암호화 후 별도 세팅
    @Mapping(target = "profileImage", ignore = true)
    @Mapping(target = "loginAttempts", ignore = true)
    @Mapping(target = "lastLoginDate", ignore = true)
    @Mapping(target = "userStatus", ignore = true)
    @Mapping(target = "roles", ignore = true) // 서비스에서 RoleRepository로 조회 후 세팅
    @Mapping(target = "posts", ignore = true)
    @Mapping(target = "comments", ignore = true)
    // BaseTimeEntity 필드
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "isDeleted", ignore = true)
    User toEntity(UserRegisterRequest request);

    // User 엔티티 -> UserProfileResponse DTO

    UserProfileResponse toUserProfileResponse(User user);


     //UserProfileUpdateRequest DTO -> 기존 User 엔티티 업데이트 (PATCH)
    void updateUserFromDto(UserProfileUpdateRequest dto, @MappingTarget User user);
}