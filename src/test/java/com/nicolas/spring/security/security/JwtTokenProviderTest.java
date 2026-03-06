package com.nicolas.spring.security.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.nicolas.spring.security.EntityMock;
import com.nicolas.spring.security.entity.User;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    private final EntityMock entityMock = new EntityMock();

    @BeforeEach
    void setUp () {
        String secretKeyToTest = "SECRET_KEY_12345_ABCDE_abcde";
        tokenProvider = new JwtTokenProvider(secretKeyToTest);
    }

    @Test
    @DisplayName ("Should generate access token successfully")
    void generateAccessToken () {
        User user = entityMock.getUser();
        user.setId(1L);
        Instant expiresAt = Instant.now().plus(10, ChronoUnit.MINUTES);

        String accessToken = tokenProvider.generateAccessToken(user, expiresAt);
        DecodedJWT decodedJWT = tokenProvider.validateAndGetToken(accessToken);
        long userId = Long.parseLong(decodedJWT.getSubject());
        String[] accessTokenParts = accessToken.split("\\.");

        Assertions.assertNotNull(accessToken);
        Assertions.assertEquals(3, accessTokenParts.length);
        Assertions.assertEquals(userId, user.getId());
    }

    @Test
    @DisplayName ("Should generate refresh token successfully")
    void generateRefreshToken () {
        User user = entityMock.getUser();
        user.setId(1L);
        Instant expiresAt = Instant.now().plus(10, ChronoUnit.MINUTES);

        String refreshToken = tokenProvider.generateRefreshToken(user, expiresAt);
        DecodedJWT decodedJWT = tokenProvider.validateAndGetToken(refreshToken);
        long userId = Long.parseLong(decodedJWT.getSubject());
        String[] accessTokenParts = refreshToken.split("\\.");

        Assertions.assertNotNull(refreshToken);
        Assertions.assertEquals(3, accessTokenParts.length);
        Assertions.assertEquals(userId, user.getId());
    }

    @Test
    @DisplayName ("Should throws 'JWTVerificationException' when the token is violated")
    void throwsExceptionWhenViolated () {
        User user = entityMock.getUser();
        user.setId(1L);
        Instant expiresAt = Instant.now().plus(10, ChronoUnit.MINUTES);

        String accessToken = tokenProvider.generateAccessToken(user, expiresAt);
        String violatedToken = accessToken + "any char";

        Assertions.assertThrows(JWTVerificationException.class, () -> tokenProvider.validateAndGetToken(violatedToken));
    }

    @Test
    @DisplayName ("Should throws 'JWTVerificationException' when the token is expired")
    void throwsExceptionWhenExpired () {
        User user = entityMock.getUser();
        user.setId(1L);
        Instant expiresAt = Instant.now().minus(10, ChronoUnit.MINUTES);

        String accessToken = tokenProvider.generateAccessToken(user, expiresAt);

        Assertions.assertThrows(JWTVerificationException.class, () -> tokenProvider.validateAndGetToken(accessToken));
    }
}