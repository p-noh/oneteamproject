package com.example.oneteamproject.domain.user.entity;


import com.example.oneteamproject.domain.comment.entity.Comment;
import com.example.oneteamproject.domain.post.entity.Post;
import com.example.oneteamproject.domain.user.Gender;
import com.example.oneteamproject.domain.user.SkinType;
import com.example.oneteamproject.domain.user.UserRole;
import com.example.oneteamproject.domain.user.UserStatus;
import com.example.oneteamproject.global.common.BaseTimeEntity; // BaseTimeEntity import
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


import java.time.LocalDate;
import java.time.LocalDateTime; // BaseTimeEntity가 사용하면 필요 없ㅇ으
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

    @Column(nullable = false)
    private int loginAttempts = 0;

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

    // ... (기존 Post, Comment 연관관계)
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Post> posts = new ArrayList<>();

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<Comment> comments = new ArrayList<>();

    @Builder
    public User(String userName, String nickName, String email, String password, LocalDate birthDate, Gender gender, SkinType skinType, UserRole userRole) {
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

    public void updateLastLoginDate() {
        this.lastLoginAt = LocalDate.now();
    }



    //Todo 서비스 레이어 대신 엔티티에서 직접 수정 로직을 처리 (상의 전)
    // public void updateProfile(String nickName, String profileImage, SkinType skinType) {
    //     this.nickName = nickName;
    //     this.profileImage = profileImage;
    //     this.skinType = skinType;
    // }
}
