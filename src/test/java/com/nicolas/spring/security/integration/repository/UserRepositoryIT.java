package com.nicolas.spring.security.integration.repository;

import com.nicolas.spring.security.repository.UserRepository;
import com.nicolas.spring.security.IntegrationTestConfig;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
public class UserRepositoryIT extends IntegrationTestConfig {

    private UserRepository repository;

    @BeforeEach
    void setUp () {
        repository.deleteAll();
    }
}
