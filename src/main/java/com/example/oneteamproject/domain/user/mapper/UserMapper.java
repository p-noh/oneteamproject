package com.example.oneteamproject.domain.user.mapper;

import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserRegisterRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import com.example.oneteamproject.domain.user.entity.User;
import org.mapstruct.*;
import com.example.oneteamproject.global.common.BaseTimeEntity;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    @Mapping(target = "password", ignore = true) // 서비스에서 암호화 후 별도 세팅

    User toEntity(UserRegisterRequest request);


    UserProfileResponse toUserProfileResponse(User user);
    void updateUserFromDto(UserProfileUpdateRequest dto, @MappingTarget User user);
}
