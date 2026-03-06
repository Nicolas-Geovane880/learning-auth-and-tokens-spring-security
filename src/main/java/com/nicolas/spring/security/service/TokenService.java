package com.nicolas.spring.security.service;

import com.nicolas.spring.security.entity.RefreshToken;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.exception.ElementNotFoundException;
import com.nicolas.spring.security.exception.IllegalTokenException;
import com.nicolas.spring.security.repository.TokensRepository;
import com.nicolas.spring.security.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import static com.nicolas.spring.security.constant.ErrorMessage.*;

@Service @RequiredArgsConstructor
public class TokenService {

    private final TokensRepository repository;

    private final JwtTokenProvider tokenProvider;

    public String generateAccessToken (User user, Instant expiresAt) {
        return tokenProvider.generateAccessToken(user, expiresAt);
    }

    public String generateAndSaveRefreshToken (User user, Instant expiresAt) {
        String rawRefreshToken = tokenProvider.generateRefreshToken(user, expiresAt);
        String hashedRefreshToken = hashToken(rawRefreshToken);
        save(hashedRefreshToken, user, expiresAt);

        return rawRefreshToken;
    }

    private void save (String hashedRefreshToken, User user, Instant expiresAt) {
        RefreshToken refreshToken = new RefreshToken(user, hashedRefreshToken, expiresAt);

        repository.save(refreshToken);
    }

    public RefreshToken verifyAndGetRefreshToken (String rawRefreshToken) {
        String hashedRefreshToken = hashToken(rawRefreshToken);

        RefreshToken refreshToken = repository.findByRefreshToken(hashedRefreshToken)
                .orElseThrow(() -> new ElementNotFoundException(REFRESH_TOKEN_NOT_FOUND));

        if (refreshToken.isExpired()) throw new IllegalTokenException(REFRESH_TOKEN_EXPIRED);

        if (refreshToken.isRevoked()) throw new IllegalTokenException(REFRESH_TOKEN_REVOKED);

        if (refreshToken.isUsed()) {
            revokeAllRefreshTokensByUserId(refreshToken.getUser().getId());
            throw new IllegalTokenException(ALL_REFRESH_TOKENS_REVOKED);
        }

        return refreshToken;
    }

    private String hashToken (String rawRefreshToken) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = messageDigest.digest(rawRefreshToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(bytes);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public void deleteAllByUserId(Long userId) {
        repository.deleteAllByUserId(userId);
    }

    public void revokeAllRefreshTokensByUserId (Long userId) {
        repository.revokeAllByUserId(userId);
    }
}
