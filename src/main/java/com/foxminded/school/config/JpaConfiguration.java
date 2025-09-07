package com.foxminded.school.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.persistence.EntityManager;

@Configuration
public class JpaConfiguration {
//TODO find working config
    @Bean
    EntityManager entityManager() {
        return null;
    }
}
