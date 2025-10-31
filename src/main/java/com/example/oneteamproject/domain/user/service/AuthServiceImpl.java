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


    @Override
    @Transactional
    public void register(UserRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("이미 사용중인 이메일입니다.");
        }
        if (userRepository.existsByNickName(request.getNickName())) {
            throw new IllegalArgumentException("이미 사용중인 닉네임입니다.");
        }


        Role userRole = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("CRITICAL: ROLE_USER가 DB에 없습니다."));

        User user = userMapper.toEntity(request);
        user.updatePassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        UserRoleMapping mapping = new UserRoleMapping(user, userRole);
        userRoleMappingRepository.save(mapping);
    }


}

/*
 * ========================================================================================
 * [ 개념 설명 (AuthServiceImpl) ]
 *
 * 1. @Service
 * - 이 클래스가 "서비스 레이어"의 컴포넌트(Bean)임을 Spring에게 알립니다.
 * - @Controller가 이 서비스를 주입(@RequiredArgsConstructor)받아 사용할 수 있게 됩니다.
 *
 * 2. @Transactional (on register method)
 * - 이 메서드 전체를 하나의 트랜잭션(작업 단위)으로 묶습니다.
 * - 5단계(userRepository.save, userRoleMappingRepository.save) 중 하나라도 실패하면,
 * 이미 저장된 user 데이터까지 모두 롤백(취소)시켜 데이터 정합성을 보장합니다. (All or Nothing)
 *
 * 3. login() 메서드가 비어있는 이유
 * - SecurityConfig에서 .formLogin()을 사용하면, Spring Security가 로그인 처리를 직접 담당합니다.
 * - 로그인 요청이 오면 SecurityConfig가 직접 UserDetailsServiceImpl을 호출하여 인증을 처리하므로,
 * AuthService의 login() 메서드는 사용되지 않습니다. (API 방식(JWT)에서는 이 메서드가 토큰을 발급합니다.)
 *
 * ========================================================================================
 * [ 데이터 흐름 (register) ]
 *
 * 1. (In)  AuthController가 `POST /api/auth/register` 요청을 받아 `UserRegisterRequest` DTO와 함께 이 메서드를 호출합니다.
 *
 * 2. (Read) `userRepository.existsByEmail(...)` / `existsByNickName(...)`
 * - DB의 `users` 테이블에 이메일/닉네임이 존재하는지 확인 (SELECT 쿼리)
 * - 존재하면 `IllegalArgumentException` 발생 -> GlobalExceptionHandler가 400 Bad Request로 응답.
 *
 * 3. (Read) `roleRepository.findByName(RoleType.ROLE_USER)`
 * - DB의 `roles` 테이블에서 'ROLE_USER' 권한(Role) 엔티티를 조회합니다. (SELECT 쿼리)
 * - (주의) DataInitializer가 이 Role을 미리 생성해두지 않았다면, `RuntimeException` 발생.
 *
 * 4. (Mem)  `userMapper.toEntity(request)`
 * - `UserRegisterRequest` DTO를 `User` 엔티티 객체로 변환합니다. (메모리 상에서)
 *
 * 5. (Mem)  `passwordEncoder.encode(request.getPassword())`
 * - DTO의 평문 비밀번호(예: "password123")를 BCrypt 해시 알고리즘으로 암호화합니다. (예: "$2a$10$...")
 *
 * 6. (Mem)  `user.updatePassword(...)`
 * - 암호화된 비밀번호를 `User` 엔티티 객체의 `password` 필드에 설정합니다.
 *
 * 7. (Write) `userRepository.save(user)`
 * - `User` 엔티티를 `users` 테이블에 저장(INSERT 쿼리)하고, DB가 생성한 `id`가 포함된 `User` 엔티티를 반환받습니다.
 *
 * 8. (Mem)  `new UserRoleMapping(user, userRole)`
 * - 방금 저장된 `User` 엔티티와 (3번에서) 조회한 `Role` 엔티티를 사용하여,
 * `UserRoleMapping` (중간 테이블) 엔티티 객체를 생성합니다.
 *
 * 9. (Write) `userRoleMappingRepository.save(mapping)`
 * - `UserRoleMapping` 엔티티를 `user_role_mappings` 테이블에 저장합니다. (INSERT 쿼리)
 *
 * 10. (Out) `@Transactional`이 종료되면서 모든 DB 작업(INSERT 2건)이 Commit됩니다.
 * - AuthController로 제어권이 돌아가고, 201 Created 응답을 반환합니다.
 * ========================================================================================
 */