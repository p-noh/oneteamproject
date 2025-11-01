package com.example.oneteamproject.domain.user.service;

import com.example.oneteamproject.domain.comment.dto.UserCommentListDto;
import com.example.oneteamproject.domain.post.dto.UserPostListDto;
import com.example.oneteamproject.domain.user.dto.UserPasswordUpdateRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import com.example.oneteamproject.global.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    UserProfileResponse getMyProfile(CustomUserDetails userDetails);

    void updateUserProfile(CustomUserDetails userDetails, UserProfileUpdateRequest request, MultipartFile profileImageFile);

    void updateMyPassword(Long userId, UserPasswordUpdateRequest request);

    void withdrawUser(CustomUserDetails userDetails, String currentPassword);

    Page<UserPostListDto> getMyPosts(
            CustomUserDetails userDetails,
            Pageable pageable,
            String searchType,
            String keyword,
            Integer rating
    );

    Page<UserCommentListDto> getMyComments(
            CustomUserDetails userDetails,
            Pageable pageable,
            String searchType,
            String keyword
    );

    void processLoginSuccess(String email);

    boolean matchesCurrentPassword(Long userId, String rawPassword);
}
