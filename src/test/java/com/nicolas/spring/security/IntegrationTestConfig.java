package com.nicolas.spring.security;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

public class IntegrationTestConfig {

    static MySQLContainer<?> mysql;

    static {
         mysql = new MySQLContainer<>("mysql:8.4.0")
                .withDatabaseName("itTestDb")
                .withUsername("itTestDb")
                .withPassword("itTestDb");

         mysql.start();
    }

    @DynamicPropertySource
    static void dbProps (DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "com.mysql.cj.jdbc.Driver");
        registry.add("spring.database-platform", () -> "org.hibernate.dialect.MySQLDialect");
    }
}
