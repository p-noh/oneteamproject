// CustomUserDetails.java (최종 디버깅 버전)

package com.example.oneteamproject.global.security;

import com.example.oneteamproject.domain.user.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
public class CustomUserDetails implements UserDetails {

    private final User user;
    private final Set<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User 객체는 null일 수 없습니다.");
        }
        this.user = user;

        this.authorities = user.getUserRoleMappings().stream()
                .map(mapping -> new SimpleGrantedAuthority(mapping.getRole().getName().name()))
                .collect(Collectors.toSet());
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getPassword() {
        return this.user.getPassword();
    }

    @Override
    public String getUsername() {
        return this.user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        // UserStatus가 null일 경우를 대비한 방어 코드 추가
        if (user.getUserStatus() == null) {
            return false; // null이면 일단 잠금 처리
        }
        return !user.getUserStatus().equals(com.example.oneteamproject.domain.user.UserStatus.SUSPENDED);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        if (user.getUserStatus() == null) {
            return false; // null이면 일단 비활성 처리
        }
        return user.getUserStatus().equals(com.example.oneteamproject.domain.user.UserStatus.ACTIVE);
    }

    // --- 편의 메서드 ---
    public Long getUserId() {
        return this.user.getId();
    }
    public String getNickName(){
        return this.user.getNickName();
    }
    public String getEmail() {
        return this.user.getEmail();
    }

    public String getProfileThumbUrl() {
        // 실제 User 객체가 가진 썸네일 URL을 반환합니다.
        // (필드명이 다르면 user.getProfileImageUrl() 등으로 변경하세요)
        return this.user.getProfileThumbUrl();
    }
}
