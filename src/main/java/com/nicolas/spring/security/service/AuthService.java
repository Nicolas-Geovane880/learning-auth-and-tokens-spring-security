package com.nicolas.spring.security.service;

import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.security.RefreshTokenRequest;
import com.nicolas.spring.security.dto.security.TokenResponse;
import com.nicolas.spring.security.dto.security.UserLoginCredentials;
import com.nicolas.spring.security.dto.security.UserRegisterCredentials;
import com.nicolas.spring.security.entity.RefreshToken;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.entity.domain.Person;
import com.nicolas.spring.security.exception.IllegalTokenException;
import com.nicolas.spring.security.mapper.PersonMapper;
import com.nicolas.spring.security.mapper.TokenMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import static com.nicolas.spring.security.constant.ConstantValues.ACCESS_TOKEN_EXPIRES_IN_MINUTES;
import static com.nicolas.spring.security.constant.ConstantValues.REFRESH_TOKEN_EXPIRES_IN_DAYS;

@Service @RequiredArgsConstructor
public class AuthService {

    private final UserService userService;

    private final TokenService tokenService;

    private final AuthenticationManager manager;

    private final TokenMapper tokenMapper;

    private final PersonMapper personMapper;

    @Transactional
    public ProfileResponse register (UserRegisterCredentials dto) {
        Person person = personMapper.parseFromRegisterCredentials(dto);

        userService.save(dto, person);

        return personMapper.parseToResponse(person, dto.email());
    }

    @Transactional
    public TokenResponse login (UserLoginCredentials loginCredentials) {
        Authentication toAuthenticate = new UsernamePasswordAuthenticationToken(loginCredentials.email(), loginCredentials.password());
        Authentication authenticated = manager.authenticate(toAuthenticate);
        User authenticatedUser = (User) authenticated.getPrincipal();

        return handleTokens(authenticatedUser);
    }

    @Transactional (noRollbackFor = IllegalTokenException.class)
    public TokenResponse refresh (RefreshTokenRequest refreshTokenDTO) {
        RefreshToken foundRefreshToken = tokenService.verifyAndGetRefreshToken(refreshTokenDTO.refreshToken());
        User linkedUser = foundRefreshToken.getUser();
        foundRefreshToken.setUsed(true);

        return handleTokens(linkedUser);
    }

    private TokenResponse handleTokens (User user) {
        Instant createdAt = Instant.now();
        Instant accessExpiresDate = Instant.now().plus(ACCESS_TOKEN_EXPIRES_IN_MINUTES, ChronoUnit.MINUTES);
        Instant refreshExpiresDate = Instant.now().plus(REFRESH_TOKEN_EXPIRES_IN_DAYS, ChronoUnit.DAYS);

        String accessToken = tokenService.generateAccessToken(user, accessExpiresDate);
        String refreshToken = tokenService.generateAndSaveRefreshToken(user, refreshExpiresDate);

        return tokenMapper.parseToResponse(accessToken, refreshToken, createdAt, accessExpiresDate, refreshExpiresDate);
    }
}
