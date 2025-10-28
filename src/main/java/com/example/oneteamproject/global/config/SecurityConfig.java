package com.example.oneteamproject.global.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // 이미 존재하는 구현체가 빈으로 등록돼 있어야 함 (예: @Service implements UserDetailsService)
    private final UserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        // DataInitializer에서 쓴 것과 동일하게 BCrypt
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService); // 기존 구현체 사용
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * 필요 시 직접 주입해서 쓸 수 있도록 노출.
     * 굳이 안 써도 Spring Security가 provider를 감지해서 내부적으로 구성한다.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // H2 콘솔 쓰면 이 두 줄 없어서 또 빡친다
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/login", "/logout",
                                "/h2-console/**",
                                "/actuator/health",
                                // 정적 리소스 경로 전형 세트
                                "/static/**", "/public/**", "/assets/**",
                                "/css/**", "/js/**", "/images/**", "/webjars/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )

                // formLogin 기본 사용. 커스텀 페이지 있으면 .loginPage("/login")로 바꿔라.
                .formLogin(Customizer.withDefaults())
                .logout(Customizer.withDefaults())

                // 우리가 등록한 DaoAuthenticationProvider를 명시적으로 포함
                .authenticationProvider(daoAuthenticationProvider(passwordEncoder()));

        return http.build();
    }
}
