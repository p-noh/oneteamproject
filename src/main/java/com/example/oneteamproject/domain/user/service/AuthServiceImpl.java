package com.example.oneteamproject.domain.user.service;

import com.example.oneteamproject.domain.user.RoleType;
import com.example.oneteamproject.domain.user.dto.UserRegisterRequest;
import com.example.oneteamproject.domain.user.entity.Role;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.entity.UserRoleMapping;
import com.example.oneteamproject.domain.user.mapper.UserMapper;
import com.example.oneteamproject.domain.user.repository.RoleRepository;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import com.example.oneteamproject.domain.user.repository.UserRoleMappingRepository;
// [수정] CustomException 및 ErrorCode import 제거
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// [수정] RuntimeException 추가 (Role을 못찾을 경우)
import java.lang.RuntimeException;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleMappingRepository userRoleMappingRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * [회원가입]
     * 1. 닉네임, 이메일 중복 검사
     * 2. 'ROLE_USER' 권한 조회
     * 3. DTO -> User 엔티티 변환 (비밀번호 암호화)
     * 4. User, UserRoleMapping 저장
     */
    @Override
    @Transactional
    public void register(UserRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 사용중인 이메일입니다.");
        }
        if (userRepository.existsByNickName(request.getNickName())) {
            throw new IllegalArgumentException("이미 사용중인 닉네임입니다.");
        }

        // 2. 기본 권한(ROLE_USER) 조회
        Role userRole = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("CRITICAL: ROLE_USER가 DB에 없습니다."));

        // 3. User 엔티티 생성 및 비밀번호 암호화
        User user = userMapper.toEntity(request);
        user.updatePassword(passwordEncoder.encode(request.getPassword()));

        // 4. User 저장
        userRepository.save(user);

        // 5. User - Role 매핑 정보 생성 및 저장
        UserRoleMapping mapping = new UserRoleMapping(user, userRole);
        userRoleMappingRepository.save(mapping);
    }


}

