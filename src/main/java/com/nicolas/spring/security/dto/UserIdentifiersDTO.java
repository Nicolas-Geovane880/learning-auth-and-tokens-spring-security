package com.nicolas.spring.security.dto;

import lombok.Builder;

@Builder
public record UserIdentifiersDTO

        (Long userId,

         Long personId){ }
