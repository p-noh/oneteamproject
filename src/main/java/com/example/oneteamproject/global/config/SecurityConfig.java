package com.example.oneteamproject.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        // URL 별 권한 설정
        http.authorizeHttpRequests(auth -> auth
                // /api/auth/** (회원가입, 로그인, 이메일 인증)은 모두 허용
                .requestMatchers("/api/auth/**").permitAll()
                // GET /api/posts/** (게시글 조회) 등 조회 API는 허용
                .requestMatchers(HttpMethod.GET, "/api/posts/**").permitAll()
                // /api/admin/** 은 "ROLE_ADMIN" 권한 필요 // 추후 수정
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // 그 외 /api/user/** (마이페이지) 등은 인증(로그인) 필요
                .requestMatchers("/api/user/**").authenticated()
                // 나머지 모든 요청은 인증 요구
                .anyRequest().authenticated()
        );

        return http.build();
    }
}
