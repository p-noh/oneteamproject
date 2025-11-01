package com.example.oneteamproject.global.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Configuration
@Setter
@ConfigurationProperties(prefix = "config.upload.root")
public class FileConfig {

    private String profileImages;

    private String postImages;

}