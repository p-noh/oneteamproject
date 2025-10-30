package com.example.oneteamproject.domain.user.entity;

import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import com.example.oneteamproject.domain.user.UserStatus;
import com.example.oneteamproject.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@NoArgsConstructor
@Table(name = "users")
@Entity
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    @Column(nullable = true)
    private String profileThumbUrl;

    private LocalDate lastLoginAt;

    @Column
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column
    @Enumerated(EnumType.STRING)
    private SkinType skinType;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserStatus userStatus = UserStatus.ACTIVE;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<UserRoleMapping> userRoleMappings = new HashSet<>();

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Post> posts;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Comment> comments;

    @Builder
    public User(String userName, String nickName, String email, String password, LocalDate birthDate, Gender gender, SkinType skinType) {
        this.userName = userName;
        this.nickName = nickName;
        this.email = email;
        this.password = password;
        this.birthDate = birthDate;
        this.gender = gender;
        this.skinType = skinType;
    }

    public void addUserRoleMapping(UserRoleMapping mapping) {
        this.userRoleMappings.add(mapping);
    }

    public void updatePassword(String encodedPassword) {
        this.password = encodedPassword;
    }

    public void updatePassword(String rawNewPassword, PasswordEncoder passwordEncoder) {
        this.password = passwordEncoder.encode(rawNewPassword);
    }

    public void updateLastLoginDate() {
        this.lastLoginAt = java.time.LocalDate.now();
    }

    public void withdraw(){
        super.delete();
        this.userStatus = UserStatus.WITHDRAWN;
    }

    public void changeNickName(String nickName) {
        if (nickName == null) return;
        this.nickName = nickName;
    }

    public void changeProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public void changeProfileThumbUrl(String profileThumbUrl) {
        this.profileThumbUrl = profileThumbUrl;
    }

    public void changeSkinType(SkinType skinType) {
        this.skinType = skinType;
    }

    public void changeGender(Gender gender) {
        this.gender = gender;
    }

    public void changeUserName(String userName) {
        this.userName = userName;
    }

    public void changeUserStatus(UserStatus status) {
        this.userStatus = status;
    }
    public void changeBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate; // null 허용(원하면 삭제 효과)
    }
}
