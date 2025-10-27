package com.example.oneteamproject.domain.user.service;

import com.example.oneteamproject.domain.user.dto.PasswordChangeRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import com.example.oneteamproject.global.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {


     //* 현재 로그인한 사용자의 프로필 조회
    UserProfileResponse getMyProfile(CustomUserDetails userDetails);

    //프로필 수정 (닉네임, 프로필 이미지, 피부타입)
    void updateMyProfile(CustomUserDetails userDetails, UserProfileUpdateRequest request);

    //비밀번호 변경
    void changePassword(CustomUserDetails userDetails, PasswordChangeRequest request);

    //내가 쓴 글 목록 조회 (페이징)


     //* 내가 쓴 댓글 목록 조회 (페이징)

}

