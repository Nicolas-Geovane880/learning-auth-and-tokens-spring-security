package com.nicolas.spring.security;

import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.ProfileUpdateRequest;
import com.nicolas.spring.security.dto.UserIdentifiersDTO;
import com.nicolas.spring.security.dto.security.*;
import com.nicolas.spring.security.entity.RefreshToken;
import com.nicolas.spring.security.entity.Role;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.entity.domain.Person;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class EntityMock {

    public Person getPerson () {
        return Person.builder()
                .name("name")
                .lastName("last name")
                .age(20)
                .build();
    }

    public Role getRoleAdmin () {
        return Role.builder()
                .description("ROLE_ADMIN")
                .build();
    }

    public Role getRoleUser () {
        return Role.builder()
                .description("ROLE_USER")
                .build();
    }

    public User getUser () {
        return User.builder()
                .email("email@mail.com")
                .password("EncodedPassword123")
                .createdAt(Instant.now())
                .roles(List.of())
                .person(getPerson())
                .build();
    }

    public User getUpdatedUser () {
        return User.builder()
                .email("updated_email@mail.com")
                .password("UpdatedEncodedPassword123")
                .createdAt(Instant.now())
                .person(getPerson())
                .roles(List.of(getRoleAdmin(), getRoleUser()))
                .build();
    }

    public UserRegisterCredentials getUserRegisterCredentials () {
        return UserRegisterCredentials.builder()
                .name("name")
                .lastName("last")
                .email("email@mail.com")
                .age(20)
                .build();
    }

    public UserLoginCredentials getUserLoginCredentials () {
        return UserLoginCredentials.builder()
                .email("email@mail.com")
                .password("EncodedPassword123")
                .build();
    }

    public ProfileResponse getPersonResponse() {
        return ProfileResponse.builder()
                .name("name")
                .lastName("last name")
                .email("email@mail.com")
                .age("20")
                .build();
    }

    public ProfileResponse getUpdatedPersonResponse () {
        return ProfileResponse.builder()
                .name("Updated name")
                .lastName("Updated name")
                .email("mail@mail.com")
                .age("20")
                .build();
    }

    public Person getUpdatedPerson () {
        return Person.builder()
                .name("Updated name")
                .lastName("Updated last name")
                .age(21)
                .build();
    }

    public UserIdentifiersDTO getUserIdentifiersDTO () {
        return UserIdentifiersDTO.builder()
                .userId(1L)
                .personId(1L)
                .build();
    }

    public ProfileUpdateRequest getPersonUpdateRequest () {
        return ProfileUpdateRequest.builder()
                .name("Updated name")
                .lastName("Updated last name")
                .build();
    }

    public UserCredentialsUpdate getUserCredentialsUpdate () {
        return UserCredentialsUpdate.builder()
                .email("Updated_email@mail.com")
                .password("UpdatedEncodedPassword123")
                .build();
    }

    public TokenResponse getTokenResponse () {
        return TokenResponse.builder()
                .accessToken("access-token-fake-123")
                .refreshToken("refresh-token-fake-123")
                .accessTokenExpiresAt(Instant.now().plus(10, ChronoUnit.MINUTES))
                .refreshTokenExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS))
                .createdAt(Instant.now())
                .build();
    }

    public RefreshTokenRequest getRefreshTokenRequest () {
        return new RefreshTokenRequest("refresh-token-fake-123");
    }

    public RefreshToken getRefreshToken (User user) {
        return RefreshToken.builder()
                .user(user)
                .refreshToken("refresh-token-fake-123")
                .expiresAt(Instant.now().plus(60, ChronoUnit.MINUTES))
                .isUsed(false)
                .isRevoked(false)
                .build();
    }

    public Authentication getAuthentication () {
        User user = getUser();
        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }
}
