package com.example.oneteamproject.global.config;

import lombok.RequiredArgsConstructor; // 1. @RequiredArgsConstructor 추가
import lombok.extern.slf4j.Slf4j;
// import org.springframework.beans.factory.annotation.Value; // 2. @Value 삭제
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Slf4j
@Configuration
@RequiredArgsConstructor // 3. final 필드 주입을 위한 생성자
public class WebConfig implements WebMvcConfigurer {

    private final FileConfig fileConfig;


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String profilePath = "file:" + fileConfig.getProfileImages(); // "file:C:/.../profileImages/"
        String postPath = "file:" + fileConfig.getPostImages();     // "file:C:/.../postImages/"

        log.info("=========================================================");

        log.info("[WebConfig] Profile URL: /uploads/profileImages/**");
        log.info("[WebConfig] Profile Path: {}", profilePath);
        registry.addResourceHandler("/uploads/profileImages/**")
                .addResourceLocations(profilePath);

        log.info("[WebConfig] Post URL: /uploads/postImages/**");
        log.info("[WebConfig] Post Path: {}", postPath);
        registry.addResourceHandler("/uploads/postImages/**")
                .addResourceLocations(postPath);

        log.info("=========================================================");
    }
}