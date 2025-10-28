package com.example.oneteamproject.domain.post.repository;

import com.example.oneteamproject.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostUserRepository extends JpaRepository<User, Long> {
}
