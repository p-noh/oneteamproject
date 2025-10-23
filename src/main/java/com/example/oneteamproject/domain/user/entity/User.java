package com.example.oneteamproject.domain.user.entity;


import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import com.example.oneteamproject.domain.user.UserRole;
import com.example.oneteamproject.domain.user.UserStatus;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;


@Getter
@NoArgsConstructor
@Table(name = "users")
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false, length = 30)
    private String userName;

    @Column(nullable = false, unique = true, length = 30)
    private String nickName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column
    private LocalDate birthDate;

    @Column(length = 255)
    private String profileImage;

    @Column(nullable = false)
    @ColumnDefault("0")
    private int loginAttempts;

    private LocalDate lastLoginDate;

    @Column
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column
    @Enumerated(EnumType.STRING)
    private SkinType skinType;

    @Column(nullable = false)
    @ColumnDefault("'ACTIVE'") // 기본값 설정, @DynamicInsert(DTO에서 값이 null일 때 DB의 DEFAULT 값을 적용)과 함께 사용
    @Enumerated(EnumType.STRING)
    private UserStatus userStatus;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole userRole; // Todo :열거 세부 구현은 아직 안함(파일만 생성)

    @Builder // 빌더
    public User(String userName, String nickName, String email, String password, LocalDate birthDate, Gender gender, SkinType skinType, UserRole userRole) {
        this.userName = userName;
        this.nickName = nickName;
        this.email = email;
        this.password = password;
        this.birthDate = birthDate;
        this.gender = gender;
        this.skinType = skinType;
        this.userRole = userRole;
        this.userStatus = UserStatus.ACTIVE; // 기본 상태
        this.loginAttempts = 0;
    }

}
