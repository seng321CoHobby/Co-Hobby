package com.cohobby;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Co-Hobby REST API container (docs/08-architecture.md, section 3.2).
 * The API is served under /api/v1 (see server.servlet.context-path).
 */
@SpringBootApplication
public class CoHobbyApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoHobbyApplication.class, args);
    }
}
