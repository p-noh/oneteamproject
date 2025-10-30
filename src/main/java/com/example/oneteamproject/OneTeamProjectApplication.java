package com.example.oneteamproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class OneTeamProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(OneTeamProjectApplication.class, args);
    }

}
