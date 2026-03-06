package com.nicolas.spring.security.controller;

import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.security.RefreshTokenRequest;
import com.nicolas.spring.security.dto.security.TokenResponse;
import com.nicolas.spring.security.dto.security.UserLoginCredentials;
import com.nicolas.spring.security.dto.security.UserRegisterCredentials;
import com.nicolas.spring.security.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping (value = "/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping (value = "/register")
    public ResponseEntity<ProfileResponse> register (@Valid @RequestBody UserRegisterCredentials registerCredentials) {
        ProfileResponse profileResponse = service.register(registerCredentials);

        return new ResponseEntity<>(profileResponse, HttpStatus.CREATED);
    }

    @PostMapping (value = "/login")
    public ResponseEntity<TokenResponse> login (@Valid @RequestBody UserLoginCredentials loginCredentials) {
        TokenResponse tokenResponse = service.login(loginCredentials);

        return new ResponseEntity<>(tokenResponse, HttpStatus.OK);
    }

    @PostMapping (value = "/refresh")
    public ResponseEntity<TokenResponse> refresh (@Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
        TokenResponse tokenResponse = service.refresh(refreshTokenRequest);

        return new ResponseEntity<>(tokenResponse, HttpStatus.OK);
    }
}
