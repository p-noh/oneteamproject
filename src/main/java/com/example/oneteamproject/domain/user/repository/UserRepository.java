package com.example.oneteamproject.domain.user.repository;

import com.example.oneteamproject.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

}
