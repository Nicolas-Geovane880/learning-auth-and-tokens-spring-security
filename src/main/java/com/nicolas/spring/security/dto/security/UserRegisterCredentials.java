package com.nicolas.spring.security.dto.security;

import jakarta.validation.constraints.*;
import lombok.Builder;
import static com.nicolas.spring.security.constant.ConstantValues.*;
import static com.nicolas.spring.security.constant.ErrorMessage.*;

@Builder
public record UserRegisterCredentials

        (@NotBlank (message = FIELD_NOT_BLANK)
         @Size(max = NAME_MAX_LENGTH, min = NAME_MIN_LENGTH, message = NAME_VALID_LENGTH)
         String name,

         @Size(max = NAME_MAX_LENGTH, min = NAME_MIN_LENGTH, message = NAME_VALID_LENGTH)
         String lastName,

         @Size(max = EMAIL_MAX_LENGTH, min = EMAIL_MIN_LENGTH, message = EMAIL_VALID_LENGTH)
         @NotBlank (message = FIELD_NOT_BLANK)
         @Email (regexp = EMAIL_REGEX, message = VALID_EMAIL)
         String email,

         @NotBlank (message = FIELD_NOT_BLANK)
         @Size(max = PASSWORD_MAX_LENGTH, min = PASSWORD_MIN_LENGTH, message = PASSWORD_VALID_LENGTH)
         String password,

         @Positive (message = FIELD_POSITIVE)
         @Max (value = AGE_MAX_VALUE, message = VALID_MAX_AGE)
         @Min (value = AGE_MIN_VALUE, message = VALID_MIN_AGE)
         int age) {}
