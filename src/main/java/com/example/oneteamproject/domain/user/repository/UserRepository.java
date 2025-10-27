package com.example.oneteamproject.domain.user.repository;

import com.example.oneteamproject.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByNickName(String nickName);
    boolean existsByEmail(String email); // 이메일 중복 검사용
    Optional<User> findByNickName(String nickName);
    Optional<User> findById(Long id);

    @Query("SELECT u FROM User u JOIN FETCH u.roles WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(@Param("email") String email);

}
