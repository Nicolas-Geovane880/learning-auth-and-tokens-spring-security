package com.nicolas.spring.security.unit.service;

import com.nicolas.spring.security.EntityMock;
import com.nicolas.spring.security.constant.ErrorMessage;
import com.nicolas.spring.security.entity.RefreshToken;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.exception.IllegalTokenException;
import com.nicolas.spring.security.repository.TokensRepository;
import com.nicolas.spring.security.security.JwtTokenProvider;
import com.nicolas.spring.security.service.TokenService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith (MockitoExtension.class)
class TokenServiceTest {

    @InjectMocks
    private TokenService service;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private TokensRepository repository;

    private final EntityMock entityMock = new EntityMock();

    @Test
    @DisplayName ("Should generate access token successfully")
    void generateAccessToken () {
        User user = entityMock.getUser();
        Instant expiresAt = Instant.now().plus(3600, ChronoUnit.SECONDS);

        when(tokenProvider.generateAccessToken(any(User.class), any(Instant.class))).thenReturn("access-token-fake-123");

        String accessToken = service.generateAccessToken(user, expiresAt);

        Assertions.assertNotNull(accessToken);
        Assertions.assertEquals("access-token-fake-123", accessToken);

        verify(tokenProvider).generateAccessToken(any(User.class), any(Instant.class));
    }

    @Test
    @DisplayName ("Should throws 'IllegalTokenException' when the refresh token is expired (when already it is saved)")
    void throwsExceptionWhenExpired () {
        RefreshToken refreshToken = entityMock.getRefreshToken(entityMock.getUser());
        refreshToken.setExpiresAt(Instant.now().minus(60, ChronoUnit.SECONDS));

        when(repository.findByRefreshToken(anyString())).thenReturn(Optional.of(refreshToken));

        IllegalTokenException ex = Assertions.assertThrows(IllegalTokenException.class, () -> service.verifyAndGetRefreshToken(anyString()));

        Assertions.assertEquals(ErrorMessage.REFRESH_TOKEN_EXPIRED, ex.getMessage());

        verify(tokenProvider, never()).generateAccessToken(any(User.class), any(Instant.class));
        verify(tokenProvider, never()).generateRefreshToken(any(User.class), any(Instant.class));
    }

    @Test
    @DisplayName ("Should throws 'IllegalTokenException' when the refresh token is revoked")
    void throwsExceptionWhenRevoked () {
        RefreshToken refreshToken = entityMock.getRefreshToken(entityMock.getUser());
        refreshToken.setRevoked(true);

        when(repository.findByRefreshToken(anyString())).thenReturn(Optional.of(refreshToken));

        IllegalTokenException ex = Assertions.assertThrows(IllegalTokenException.class, () -> service.verifyAndGetRefreshToken(anyString()));

        Assertions.assertEquals(ErrorMessage.REFRESH_TOKEN_REVOKED, ex.getMessage());

        verify(tokenProvider, never()).generateAccessToken(any(User.class), any(Instant.class));
        verify(tokenProvider, never()).generateRefreshToken(any(User.class), any(Instant.class));
    }

    @Test
    @DisplayName ("Should throws 'IllegalTokenException' when the refresh token is used but requested, and revoke all refresh tokens for security")
    void throwsExceptionAndRevokeAll () {
        User fakeUser = entityMock.getUser();
        fakeUser.setId(1L);

        RefreshToken refreshToken = entityMock.getRefreshToken(fakeUser);
        refreshToken.setUsed(true);

        when(repository.findByRefreshToken(anyString())).thenReturn(Optional.of(refreshToken));

        IllegalTokenException ex = Assertions.assertThrows(IllegalTokenException.class, () -> service.verifyAndGetRefreshToken(refreshToken.getRefreshToken()));

        Assertions.assertEquals(ErrorMessage.ALL_REFRESH_TOKENS_REVOKED, ex.getMessage());

        verify(repository).revokeAllByUserId(fakeUser.getId());
        verify(tokenProvider, never()).generateAccessToken(any(User.class), any(Instant.class));
        verify(tokenProvider, never()).generateRefreshToken(any(User.class), any(Instant.class));
    }
}