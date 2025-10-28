package com.example.oneteamproject.domain.user.repository;

import com.example.oneteamproject.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByNickName(String nickName);
    boolean existsByEmail(String email);
    Optional<User> findByNickName(String nickName);
    @Query("""
        select distinct u
        from User u
        left join fetch u.userRoleMappings m
        left join fetch m.role r
        where u.email = :email
    """)
    Optional<User> findByEmailWithRoles(@Param("email") String email);

    // 수정본: userRoleMappings를 통해 role까지 fetch join
    @Query("""
        select distinct u
        from User u
        left join fetch u.userRoleMappings m
        left join fetch m.role r
        where u.email = :email
    """)
    Optional<User> findByEmailWithRoles(@Param("email") String email);
}

