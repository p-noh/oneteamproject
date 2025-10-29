// CustomUserDetails.java (최종 디버깅 버전)

package com.example.oneteamproject.global.security;

import com.example.oneteamproject.domain.user.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public class CustomUserDetails implements UserDetails {

    private final User user;
    private final Set<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        System.out.println(">>> CustomUserDetails: 생성자 시작");

        if (user == null) {
            System.err.println("!!!!!!!!!! FATAL: User 객체가 null입니다 !!!!!!!!!!");
            throw new IllegalArgumentException("User 객체는 null일 수 없습니다.");
        }
        this.user = user;

        System.out.println(">>> CustomUserDetails: 권한 설정 시작");
        this.authorities = user.getUserRoleMappings().stream()
                .map(mapping -> new SimpleGrantedAuthority(mapping.getRole().getName().name()))
                .collect(Collectors.toSet());
        System.out.println(">>> CustomUserDetails: 생성자 완료. 권한: " + this.authorities);
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        System.out.println(">>> CustomUserDetails: getAuthorities() 호출됨");
        return this.authorities;
    }

    @Override
    public String getPassword() {
        System.out.println(">>> CustomUserDetails: getPassword() 호출됨");
        return this.user.getPassword();
    }

    @Override
    public String getUsername() {
        System.out.println(">>> CustomUserDetails: getUsername() 호출됨");
        return this.user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        System.out.println(">>> CustomUserDetails: isAccountNonExpired() 호출됨");
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        System.out.println(">>> CustomUserDetails: isAccountNonLocked() 호출됨");
        // UserStatus가 null일 경우를 대비한 방어 코드 추가
        if (user.getUserStatus() == null) {
            System.err.println("!!!!!!!!!! WARN: user.getUserStatus()가 null입니다 !!!!!!!!!!");
            return false; // null이면 일단 잠금 처리
        }
        return !user.getUserStatus().equals(com.example.oneteamproject.domain.user.UserStatus.SUSPENDED);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        System.out.println(">>> CustomUserDetails: isCredentialsNonExpired() 호출됨");
        return true;
    }

    @Override
    public boolean isEnabled() {
        System.out.println(">>> CustomUserDetails: isEnabled() 호출됨");
        // UserStatus가 null일 경우를 대비한 방어 코드 추가
        if (user.getUserStatus() == null) {
            System.err.println("!!!!!!!!!! WARN: user.getUserStatus()가 null입니다 !!!!!!!!!!");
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
    public User getUser() {
        return this.user;
    }
}