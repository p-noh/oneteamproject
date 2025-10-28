package com.example.oneteamproject.domain.user.service;

import com.example.oneteamproject.domain.user.dto.PasswordChangeRequest;
import com.example.oneteamproject.domain.user.dto.UserProfileResponse;
import com.example.oneteamproject.domain.user.dto.UserProfileUpdateRequest;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.mapper.UserMapper;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import com.example.oneteamproject.global.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//Todo 이권님 코드와 연결하기 혹은 따로 생성
//import com.example.oneteamproject.domain.post.dto.UserPostListDto;
//import com.example.oneteamproject.domain.comment.dto.UserCommentListDto;
//import com.example.oneteamproject.domain.comment.mapper.CommentMapper;
//import com.example.oneteamproject.domain.post.mapper.PostMapper;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.repository.PostRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl /*implements UserService*/ { // 인터페이스 구현

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder; // globla/config/Security Config 생성 및 Bean 등록

    //// 프로필 정보 가져오기(CustomUserDetails(시큐리티에서 엔티티 다루는 설정 이해 후 추가)
//    @Override
//    public UserProfileResponse getMyProfile(CustomUserDetails userDetails) {
//        User user = findUserById(userDetails.getUserId());
//        return userMapper.toUserProfileResponse(user);
//    }

    // @Override
    @Transactional
    public void updateMyProfile(CustomUserDetails userDetails, UserProfileUpdateRequest request) {
        User user = findUserById(userDetails.getUserId());

        // 닉네임 변경 시 중복 검사 (현재 닉네임과 다를 경우에만)
        if (request.getNickName() != null && !user.getNickName().equals(request.getNickName())) {
            if (userRepository.existsByNickName(request.getNickName())) {
                throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
            }
        }

        // Mapper의 updateUserFromDto (Patch) 메서드를 사용하여 엔티티 업데이트
        userMapper.updateUserFromDto(request, user);

    }

    // @Override
    @Transactional
    public void changePassword(CustomUserDetails userDetails, PasswordChangeRequest request) {
        User user = findUserById(userDetails.getUserId());

        // 1. 현재 비밀번호 일치 여부 확인
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");        }

        // 2. 새 비밀번호 암호화 및 업데이트
        user.updatePassword(passwordEncoder.encode(request.getNewPassword()));
    }

//    @Override 내가 쓴 글 목록 조회 (페이징)
//    public Page<UserPostListDto>{}
//    @Override 내가 쓴 댓글 목록 조회 (페이징)
//    public Page<UserCommentListDto>{}



    // id로 유저 조회
    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found with ID: " + userId));
    }
}

