package com.nicolas.spring.security.dto.security;

import jakarta.validation.constraints.NotBlank;
import static com.nicolas.spring.security.constant.ErrorMessage.FIELD_NOT_BLANK;

public record RefreshTokenRequest

        (@NotBlank (message = FIELD_NOT_BLANK)
         String refreshToken) {}
