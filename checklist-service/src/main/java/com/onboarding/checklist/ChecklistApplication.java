package com.onboarding.checklist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class ChecklistApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChecklistApplication.class, args);
    }
}
