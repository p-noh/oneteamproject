package com.example.oneteamproject.domain.user.mapper;

import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserRegisterRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.Named;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    @Mapping(source = "id", target = "userId")
    @Mapping(source = "createdAt", target = "joinDate")
    @Mapping(source = "birthDate", target = "birthDate", qualifiedByName = "toLocalDate")
    UserProfileResponse toProfileResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "userStatus", ignore = true)
    @Mapping(target = "profileImage", ignore = true)
    @Mapping(target = "loginAttempts", ignore = true)
    @Mapping(target = "lastLoginDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(source = "birthDate", target = "birthDate", qualifiedByName = "toLocalDateTime")
    User toEntity(UserRegisterRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "userName", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "birthDate", ignore = true)
    @Mapping(target = "gender", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "userStatus", ignore = true)
    @Mapping(target = "loginAttempts", ignore = true)
    @Mapping(target = "lastLoginDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateFromDto(UserRegisterRequest request, @MappingTarget User user);


    @Named("toLocalDate")
    default LocalDate toLocalDate(LocalDateTime localDateTime) {
        return (localDateTime != null) ? localDateTime.toLocalDate() : null;
    }

    @Named("toLocalDateTime")
    default LocalDateTime toLocalDateTime(LocalDate localDate) {
        return (localDate != null) ? localDate.atStartOfDay() : null;
    }
}