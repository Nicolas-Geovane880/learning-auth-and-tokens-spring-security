package com.nicolas.spring.security.dto.security;

import lombok.*;
import java.time.Instant;

@Builder
public record TokenResponse

        (String accessToken,

         String refreshToken,

         Instant createdAt,

         Instant accessTokenExpiresAt,

         Instant refreshTokenExpiresAt){}
