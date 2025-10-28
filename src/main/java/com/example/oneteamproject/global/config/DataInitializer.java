package com.example.oneteamproject.global.config;

import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.RoleType;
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

@Slf4j
@Component
@Profile("local")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleMappingRepository userRoleMappingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Initializing default roles...");
        Role userRole = initializeRole(RoleType.ROLE_USER);
        Role adminRole = initializeRole(RoleType.ROLE_ADMIN);
        log.info("Role initialization finished.");

        if (userRepository.count() > 0) {
            log.info("데이터베이스가 비어있지 않아 [샘플 유저] 초기화를 건너뜁니다.");
            return;
        }

        log.info("[샘플 유저] 초기화를 시작합니다...");
        createUser("관리자", "admin", "admin@example.com", "password123", adminRole);
        createUser("일반유저", "user", "user@example.com", "password123", userRole);
        log.info("[샘플 유저] 초기화가 성공적으로 완료되었습니다.");
    }

    private Role initializeRole(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseGet(() -> {
                    Role saved = roleRepository.save(new Role(roleType));
                    log.info("Created '{}' role.", roleType.name());
                    return saved;
                });
    }

    private User createUser(String userName, String nickName, String email, String rawPassword, Role role) {
        User user = User.builder()
                .userName(userName)
                .nickName(nickName)
                .email(email)
                .birthDate(LocalDate.now().minusYears(25))
                .gender(Gender.MALE)
                .skinType(SkinType.NORMAL)
                .build();

        user.updatePassword(passwordEncoder.encode(rawPassword));
        userRepository.save(user);

        UserRoleMapping mapping = new UserRoleMapping(user, role);
        userRoleMappingRepository.save(mapping);
        user.addUserRoleMapping(mapping);

        return user;
    }
}

