package com.example.oneteamproject.domain.user.repository;

import com.example.oneteamproject.domain.user.RoleType;
import com.example.oneteamproject.domain.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

     //역할 이름으로 Role 엔티티 찾기. (ex: "ROLE_USER")
     Optional<Role> findByName(RoleType name);
}
