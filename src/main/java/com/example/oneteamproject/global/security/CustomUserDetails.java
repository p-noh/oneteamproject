package com.example.oneteamproject.global.security;

import com.example.oneteamproject.domain.user.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;
import java.util.stream.Collectors;

public class CustomUserDetails implements UserDetails {

    private final User user;
    private final Set<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.user = user;

        this.authorities = user.getUserRoleMappings().stream()
                .map(mapping -> new SimpleGrantedAuthority(/*"ROLE_" +*/ mapping.getRole().getName().name()))
                .collect(Collectors.toSet()); // 권한(역할) 설정
    }

 // 간편 매서드( 필요한 매서드 있으면 추가 가능)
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



    @Override
    public Collection<? extends GrantedAuthority> getAuthorities(){
        return this.authorities;
        // return List.of(new SimpleGrantedAuthority(user.getUserRoleMappings()));
    }

    @Override
    public String getPassword() {
        return this.user.getPassword();
    }

    @Override
    public String getUsername() {
        // Spring Security의 'username'을 email 필드로 사용
        return this.user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // 계정 만료 여부 (UserStatus 활용 가능)
    }

    @Override
    public boolean isAccountNonLocked() {
        // UserStatus.SUSPENDED (정지) 상태일 때 false 반환 가능
        return !user.getUserStatus().equals(com.example.oneteamproject.domain.user.UserStatus.SUSPENDED);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // 비밀번호 만료 여부
    }

    @Override
    public boolean isEnabled() {
        // UserStatus.ACTIVE (활성) 상태일 때 true 반환
        return user.getUserStatus().equals(com.example.oneteamproject.domain.user.UserStatus.ACTIVE);
    }
}

