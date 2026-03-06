package com.nicolas.spring.security.dto;

import lombok.Builder;

@Builder
public record ProfileResponse

        (String name,

         String lastName,

         String email,

         String age) {}
