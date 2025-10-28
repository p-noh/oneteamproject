package com.example.oneteamproject.domain.user.entity;

import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import com.example.oneteamproject.domain.user.entity.Role;
import com.example.oneteamproject.domain.user.entity.User;
import com.example.oneteamproject.domain.user.entity.UserRoleMapping;
import com.example.oneteamproject.domain.user.repository.RoleRepository;
import com.example.oneteamproject.domain.user.repository.UserRepository;
import com.example.oneteamproject.domain.user.repository.UserRoleMappingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;


@Slf4j
@Component
@Profile("root") // local 프로필에서만 활성화
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    // (필수) 마스터 데이터
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleMappingRepository userRoleMappingRepository;
    private final PasswordEncoder passwordEncoder;

    // (참고) Board, Post, Comment Repository 의존성 제거됨 (로그인 테스트에 불필요)

    private static final String ROLE_USER = "ROLE_USER";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // --- 1. 마스터 데이터 (Role) 초기화 ---
        log.info("Initializing default roles...");
        Role userRole = initializeRole(ROLE_USER);
        Role adminRole = initializeRole(ROLE_ADMIN);
        log.info("Role initialization finished.");


        // --- 2. 샘플 데이터 초기화 (User) ---
        if (userRepository.count() > 0) {
            log.info("데이터베이스가 비어있지 않아 [샘플 유저] 초기화를 건너뜁니다.");
            return;
        }

        log.info("[샘플 유저] 초기화를 시작합니다...");

        // 1. 관리자 유저 생성
        createUser("관리자", "admin", "admin@example.com", "password123", adminRole);

        // 2. 일반 유저 생성
        createUser("일반유저", "user", "user@example.com", "password123", userRole);


        log.info("[샘플 유저] 초기화가 성공적으로 완료되었습니다.");
        log.info("Test Admin User: admin@example.com / password123");
        log.info("Test Normal User: user@example.com / password123");
    }



    /**
     * (마스터 데이터) Role 엔티티 초기화
     */
    private Role initializeRole(String roleName) {
        Optional<Role> role = roleRepository.findByName(roleName);
        if (role.isEmpty()) {
            // (주의) Role 엔티티에 'public Role(String name)' 생성자가 필요합니다.
            try {
                // Role 엔티티에 public Role(String name) 생성자가 있다고 가정
                Role newRole = Role.class.getConstructor(String.class).newInstance(roleName);
                log.info("Created '{}' role.", roleName);
                return roleRepository.save(newRole);
            } catch (Exception e) {
                log.error("'{}' Role 초기화 실패. Role 엔티티에 'public Role(String name)' 생성자를 추가하세요.", roleName, e);
                throw new RuntimeException(e);
            }
        }
        return role.get();
    }


    private User createUser(String userName, String nickName, String email, String rawPassword, Role role) {
        // 1. User 엔티티 생성 (Builder 사용)
        User user = User.builder()
                .userName(userName)
                .nickName(nickName)
                .email(email)
                .birthDate(LocalDate.now().minusYears(25)) // Mock 데이터
                .gender(Gender.MALE) // Mock 데이터
                .skinType(SkinType.NORMAL) // Mock 데이터
                // userStatus는 기본값 (ACTIVE) 사용
                .build();

        // 2. 비밀번호 암호화 (엔티티 내부 메서드 사용)
        user.updatePassword(passwordEncoder.encode(rawPassword));
        userRepository.save(user);

        UserRoleMapping mapping = new UserRoleMapping(user, role);
        userRoleMappingRepository.save(mapping);

        user.addUserRoleMapping(mapping);
        return user;
    }
}

