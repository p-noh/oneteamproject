package com.example.oneteamproject.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // 브라우저가 접근할 URL 경로 (그대로 /uploads/**)
    private String resourcePath = "/uploads/**";

    // [수정!] 실제 파일이 저장될 *절대 경로*
    private String savePath = "file:///C:/Users/박진현/java_pra/ideaProjects/uploads/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(resourcePath)
                .addResourceLocations(savePath);
    }
}