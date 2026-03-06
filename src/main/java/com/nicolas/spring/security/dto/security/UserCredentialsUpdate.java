package com.nicolas.spring.security.dto.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import static com.nicolas.spring.security.constant.ConstantValues.*;
import static com.nicolas.spring.security.constant.ErrorMessage.*;

@Builder
public record UserCredentialsUpdate

        (@Email (regexp = EMAIL_REGEX, message = VALID_EMAIL)
         String email,

         @Size (max = PASSWORD_MAX_LENGTH, min = PASSWORD_MIN_LENGTH, message = NAME_VALID_LENGTH)
         String password) {
}
