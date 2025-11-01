package com.example.oneteamproject.global.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Paths;

@Configuration
@ConfigurationProperties(prefix = "config.upload")
@Getter
@Setter
public class FileConfig {

    private String root;

    /** 자바에서 동적으로 반환 */
    public String getProfileImages() {
        return Paths.get(root, "profileImages").toString();
    }

    public String getPostImages() {
        return Paths.get(root, "postImages").toString();
    }
}
