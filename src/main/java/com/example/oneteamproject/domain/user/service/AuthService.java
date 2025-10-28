package com.example.oneteamproject.domain.user.service;

import com.example.oneteamproject.domain.user.dto.LoginRequest;
import com.example.oneteamproject.domain.user.dto.UserRegisterRequest;


public interface AuthService {
    // 회원가입
    void register(UserRegisterRequest request);

}