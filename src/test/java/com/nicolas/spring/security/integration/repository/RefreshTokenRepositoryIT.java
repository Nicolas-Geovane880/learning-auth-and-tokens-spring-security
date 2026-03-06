package com.nicolas.spring.security.integration.repository;

import com.nicolas.spring.security.EntityMock;
import com.nicolas.spring.security.IntegrationTestConfig;
import com.nicolas.spring.security.entity.RefreshToken;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.repository.TokensRepository;
import com.nicolas.spring.security.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.List;
import java.util.Optional;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
public class RefreshTokenRepositoryIT extends IntegrationTestConfig {

    @Autowired
    private TokensRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager manager;

    private final EntityMock entityMock = new EntityMock();

    @BeforeEach
    void setUp () {
        repository.deleteAll();
    }

    @Test
    @DisplayName ("Should save the refresh token in the database successfully")
    void save () {
        User savedUser = userRepository.save(entityMock.getUser());

        RefreshToken savedRefreshToken = repository.save(entityMock.getRefreshToken(savedUser));

        manager.flush();
        manager.clear();

        Optional<RefreshToken> optRefreshToken = repository.findById(savedRefreshToken.getId());

        Assertions.assertTrue(optRefreshToken.isPresent());
        Assertions.assertEquals(optRefreshToken.get().getUser().getId(), savedRefreshToken.getUser().getId());
        Assertions.assertEquals(optRefreshToken.get().getRefreshToken(), savedRefreshToken.getRefreshToken());
    }

    @Test
    @DisplayName ("Should find the refresh token by id successfully")
    void findById () {
        User savedUser = userRepository.save(entityMock.getUser());

        RefreshToken savedRefreshToken = repository.save(entityMock.getRefreshToken(savedUser));

        manager.flush();
        manager.clear();

        Optional<RefreshToken> optRefreshToken = repository.findById(savedRefreshToken.getId());

        Assertions.assertTrue(optRefreshToken.isPresent());
        Assertions.assertEquals(optRefreshToken.get().getUser().getId(), savedRefreshToken.getUser().getId());
        Assertions.assertEquals(optRefreshToken.get().getRefreshToken(), savedRefreshToken.getRefreshToken());
    }

    @Test
    @DisplayName ("Should revoke all refresh tokens by the user id successfully")
    void revokeAll () {
        User savedUser = userRepository.save(entityMock.getUser());

        repository.save(entityMock.getRefreshToken(savedUser));
        RefreshToken secondRefreshToken = entityMock.getRefreshToken(savedUser);
        secondRefreshToken.setRefreshToken("second-refresh-token-fake-123"); //To not fall into the duplicated key error
        repository.save(secondRefreshToken);

        repository.revokeAllByUserId(savedUser.getId());

        manager.flush();
        manager.clear();

        List<RefreshToken> allRevoked = repository.findAllByUserId(savedUser.getId());

        Assertions.assertTrue(allRevoked.stream().allMatch(RefreshToken::isRevoked));
    }

    @Test
    @DisplayName ("Should find the refresh token by their refresh token (String value) successfully")
    void findByRefreshToken () {
        User savedUser = userRepository.save(entityMock.getUser());

        RefreshToken refreshToken = entityMock.getRefreshToken(savedUser);
        String refreshTokenStr = refreshToken.getRefreshToken();

        repository.save(refreshToken);

        manager.flush();
        manager.clear();

        Optional<RefreshToken> optRefreshToken = repository.findByRefreshToken(refreshTokenStr);

        Assertions.assertTrue(optRefreshToken.isPresent());
        Assertions.assertEquals(refreshTokenStr, optRefreshToken.get().getRefreshToken());
        Assertions.assertEquals(refreshToken.getUser().getId(), optRefreshToken.get().getUser().getId());
    }
}
