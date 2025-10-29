// AuthenticationEventListener.java (새로 만드는 파일)
package com.example.oneteamproject.global.security;

import com.example.oneteamproject.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationEventListener {

    private final UserService userService;


    @EventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleAuthenticationSuccess(AuthenticationSuccessEvent event) {
        String email = event.getAuthentication().getName();
        log.info("Authentication success for email: {}. Updating last login time.", email);
        try {
            userService.processLoginSuccess(email);
        } catch (Exception e) {
            // 혹시 모를 에러 발생 시 로그를 남겨서 원인을 추적합니다.
            log.error("Failed to process login success for email: {}", email, e);
        }
    }
}