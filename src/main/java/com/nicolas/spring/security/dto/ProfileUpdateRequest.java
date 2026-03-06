package com.nicolas.spring.security.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import static com.nicolas.spring.security.constant.ConstantValues.*;
import static com.nicolas.spring.security.constant.ConstantValues.AGE_MIN_VALUE;
import static com.nicolas.spring.security.constant.ErrorMessage.*;
import static com.nicolas.spring.security.constant.ErrorMessage.VALID_MIN_AGE;

@Builder
public record ProfileUpdateRequest

        (@Size(max = NAME_MAX_LENGTH, min = NAME_MIN_LENGTH, message = NAME_VALID_LENGTH)
         String name,

         @Size(max = NAME_MAX_LENGTH, min = NAME_MIN_LENGTH, message = NAME_VALID_LENGTH)
         String lastName){}
