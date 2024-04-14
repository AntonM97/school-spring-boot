package com.foxminded.school.spring.console.dao.jdbc;

import org.junit.jupiter.api.BeforeAll;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

public class TestcontainerTest {

    private static PostgreSQLContainer<?> container = new PostgreSQLContainer<>("postgres:alpine3.19").withReuse(true);
    
    @DynamicPropertySource
    public static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }
    
    @BeforeAll
    public static void setUp() {
        container.start();
    }
}
