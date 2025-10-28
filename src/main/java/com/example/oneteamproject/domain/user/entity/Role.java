package com.example.oneteamproject.domain.user.entity;

import com.example.oneteamproject.domain.user.RoleType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING) // 열거로 수정
    @Column(nullable = false, unique = true, length = 50)
    private RoleType name;

    @OneToMany(mappedBy = "role") //UserRoleMapping(중간테이블)과 연결
    private Set<UserRoleMapping> userRoleMappings = new HashSet<>();

    @Builder
    public Role(RoleType name) {
        this.name = name;
    }
}
