package com.nicolas.spring.security.mapper;

import com.nicolas.spring.security.dto.security.TokenResponse;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import java.time.Instant;

@Mapper (componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class TokenMapper {

    public TokenResponse parseToResponse(String accessToken,
                                                 String refreshToken,
                                                 Instant createdAt,
                                                 Instant accessExpiresDate,
                                                 Instant refreshExpiresDate) {
        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .createdAt(createdAt)
                .accessTokenExpiresAt(accessExpiresDate)
                .refreshTokenExpiresAt(refreshExpiresDate)
                .build();
    }
}
