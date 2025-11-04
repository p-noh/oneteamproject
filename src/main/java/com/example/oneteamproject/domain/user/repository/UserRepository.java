package com.example.oneteamproject.domain.user.repository;

import com.example.oneteamproject.domain.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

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

    Optional<User> findByEmail(String email);

    Page<User> findByEmailContainingIgnoreCaseAndDeletedAtIsNull(String keyword, Pageable pageable);

    Page<User> findByUserNameContainingIgnoreCaseAndDeletedAtIsNull(String keyword, Pageable pageable);

    Page<User> findByNickNameContainingIgnoreCaseAndDeletedAtIsNull(String keyword, Pageable pageable);

    Page<User> findByEmailContainingIgnoreCaseAndDeletedAtIsNotNull(String keyword, Pageable pageable);

    Page<User> findByNickNameContainingIgnoreCaseAndDeletedAtIsNotNull(String keyword, Pageable pageable);

    Page<User> findByUserNameContainingIgnoreCaseAndDeletedAtIsNotNull(String keyword, Pageable pageable);

    Page<User> findByDeletedAtIsNotNull(Pageable pageable);

    Page<User> findByDeletedAtIsNull(Pageable pageable);

    Page<User> findByEmailContainingIgnoreCase(String keyword, Pageable pageable);

    Page<User> findByNickNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<User> findByUserNameContainingIgnoreCase(String keyword, Pageable pageable);
}
