package com.example.oneteamproject.domain.user.service;

import com.example.oneteamproject.domain.comment.dto.UserCommentListDto;
import com.example.oneteamproject.domain.comment.repository.CommentRepository;
import com.example.oneteamproject.domain.post.dto.UserPostListDto;
import com.example.oneteamproject.domain.post.repository.PostRepository;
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
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.lang.IllegalArgumentException;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;


    private User findUserFromUserDetails(CustomUserDetails userDetails) {
        return userRepository.findById(userDetails.getUserId())
                .orElseThrow(() -> new NoSuchElementException("ID: " + userDetails.getUserId() + "에 해당하는 유저를 찾을 수 없습니다. (로그인 정보 오류)"));
    }


    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMyProfile(CustomUserDetails userDetails) {
        User user = findUserFromUserDetails(userDetails);
        return userMapper.toUserProfileResponse(user);
    }


    @Override
    @Transactional
    public void updateUserProfile(CustomUserDetails userDetails, UserProfileUpdateRequest request) {
        User user = findUserFromUserDetails(userDetails);
        if (!user.getNickName().equals(request.getNickName()) &&
                userRepository.existsByNickName(request.getNickName())) {
            throw new IllegalArgumentException("이미 사용중인 닉네임입니다.");
        }
        userMapper.updateUserFromDto(request, user);
    }


    @Override
    @Transactional
    public void changePassword(CustomUserDetails userDetails, PasswordChangeRequest request) {
        User user = findUserFromUserDetails(userDetails);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }
        if (request.getNewPassword() == null || !request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new IllegalArgumentException("새 비밀번호와 확인 비밀번호가 일치하지 않습니다.");
        }
        user.updatePassword(passwordEncoder.encode(request.getNewPassword()));
    }


    @Override
    @Transactional
    public void withdrawUser(CustomUserDetails userDetails, String currentPassword) {
        User user = findUserFromUserDetails(userDetails);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
        user.withdraw();
    }


    @Override
    @Transactional(readOnly = true)
    public Page<UserPostListDto> getMyPosts(CustomUserDetails userDetails, Pageable pageable) {
        return postRepository.findByUser_Id(userDetails.getUserId(), pageable)
                .map(post -> UserPostListDto.builder()
                        .postId(post.getId())
                        .title(post.getTitle())
                        .boardName(post.getBoard().getBoardName())
                        .createdAt(post.getCreatedAt())
                        .rating(post.getRating())
                        .build());
    }


    @Override
    @Transactional(readOnly = true)
    public Page<UserCommentListDto> getMyComments(CustomUserDetails userDetails, Pageable pageable) {
        return commentRepository.findByUser_IdAndDeletedAtIsNull(userDetails.getUserId(), pageable)
                .map(c -> UserCommentListDto.builder()
                        .commentId(c.getId())
                        .commentContent(c.getCommentContent())
                        .postTitle(c.getPost().getTitle())
                        .createdAt(c.getCreatedAt())
                        .build());
    }


    @Override
    @Transactional
    public void processLoginSuccess(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.updateLastLoginDate();
            userRepository.save(user);
        });
    }
}