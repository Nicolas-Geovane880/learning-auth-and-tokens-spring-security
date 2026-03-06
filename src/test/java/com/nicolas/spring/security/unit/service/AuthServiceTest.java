package com.nicolas.spring.security.unit.service;

import com.nicolas.spring.security.EntityMock;
import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.security.RefreshTokenRequest;
import com.nicolas.spring.security.dto.security.TokenResponse;
import com.nicolas.spring.security.dto.security.UserLoginCredentials;
import com.nicolas.spring.security.dto.security.UserRegisterCredentials;
import com.nicolas.spring.security.entity.RefreshToken;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.entity.domain.Person;
import com.nicolas.spring.security.mapper.PersonMapper;
import com.nicolas.spring.security.mapper.TokenMapper;
import com.nicolas.spring.security.service.AuthService;
import com.nicolas.spring.security.service.TokenService;
import com.nicolas.spring.security.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import java.time.Instant;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith (MockitoExtension.class)
class AuthServiceTest {

    @InjectMocks
    private AuthService service;

    @Mock
    private UserService userService;

    @Mock
    private TokenService tokenService;

    @Mock
    private AuthenticationManager manager;

    @Mock
    private PersonMapper personMapper;

    @Mock
    private TokenMapper tokenMapper;

    private final EntityMock entityMock = new EntityMock();

    @Test
    @DisplayName ("Should register an user successfully")
    void register() {
        UserRegisterCredentials fakeDTO = entityMock.getUserRegisterCredentials();
        Person fakePerson = entityMock.getPerson();
        ProfileResponse fakeProfileResponse = entityMock.getPersonResponse();

        when(personMapper.parseFromRegisterCredentials(fakeDTO)).thenReturn(fakePerson);
        when(personMapper.parseToResponse(fakePerson, fakeDTO.email())).thenReturn(fakeProfileResponse);

        ProfileResponse registered = service.register(fakeDTO);

        Assertions.assertNotNull(registered);
        Assertions.assertEquals(registered.email(), fakeDTO.email());

        verify(personMapper).parseFromRegisterCredentials(fakeDTO);
        verify(userService).save(fakeDTO, fakePerson);
        verify(personMapper).parseToResponse(fakePerson, fakeDTO.email());
    }

    @Test
    @DisplayName ("Should login an user successfully")
    void login() {
        UserLoginCredentials fakeDTO = entityMock.getUserLoginCredentials();
        Authentication fakeAuthenticated = entityMock.getAuthentication();
        TokenResponse fakeTokenResponse = entityMock.getTokenResponse();

        when(manager.authenticate(any(Authentication.class))).thenReturn(fakeAuthenticated);
        when(tokenService.generateAccessToken(any(User.class), any(Instant.class))).thenReturn("access-token-fake-123");
        when(tokenService.generateAndSaveRefreshToken(any(User.class), any(Instant.class))).thenReturn("refresh-token-fake-123");
        when(tokenMapper.parseToResponse(any(), any(), any(), any(), any())).thenReturn(fakeTokenResponse);

        TokenResponse tokenResponse = service.login(fakeDTO);

        Assertions.assertNotNull(tokenResponse);
        Assertions.assertEquals("access-token-fake-123", tokenResponse.accessToken());
        Assertions.assertEquals("refresh-token-fake-123", tokenResponse.refreshToken());

        verify(manager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(tokenService).generateAccessToken(any(User.class), any(Instant.class));
        verify(tokenService).generateAndSaveRefreshToken(any(User.class), any(Instant.class));
    }

    @Test
    @DisplayName ("Should refresh the tokens successfully")
    void refresh() {
        RefreshTokenRequest fakeDTO = entityMock.getRefreshTokenRequest();
        RefreshToken fakeRefreshToken = entityMock.getRefreshToken(entityMock.getUser());
        TokenResponse fakeTokenResponse = entityMock.getTokenResponse();

        when(tokenService.verifyAndGetRefreshToken(anyString())).thenReturn(fakeRefreshToken);
        when(tokenService.generateAccessToken(any(User.class), any(Instant.class))).thenReturn("access-token-fake-123");
        when(tokenService.generateAndSaveRefreshToken(any(User.class), any(Instant.class))).thenReturn("refresh-token-fake-123");
        when(tokenMapper.parseToResponse(any(), any(), any(), any(), any())).thenReturn(fakeTokenResponse);

        TokenResponse tokenResponse = service.refresh(fakeDTO);

        Assertions.assertNotNull(tokenResponse);
        Assertions.assertEquals("access-token-fake-123", tokenResponse.accessToken());
        Assertions.assertEquals("refresh-token-fake-123", tokenResponse.refreshToken());

        verify(tokenService).verifyAndGetRefreshToken(anyString());
        verify(tokenService).generateAccessToken(any(User.class), any(Instant.class));
        verify(tokenService).generateAndSaveRefreshToken(any(User.class), any(Instant.class));
    }
}