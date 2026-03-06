package com.nicolas.spring.security.controller;

import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.ProfileUpdateRequest;
import com.nicolas.spring.security.dto.security.UserCredentialsUpdate;
import com.nicolas.spring.security.service.UserProfileService;
import com.nicolas.spring.security.service.UserService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping (value = "/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserProfileService profileService;

    private final UserService userService;

    @GetMapping (value = "/get-profile/{userId}")
    @PreAuthorize ("hasRole('ADMIN')")
    public ResponseEntity<ProfileResponse> getProfileById (@Positive @PathVariable Long userId) {
        ProfileResponse profile = profileService.me(userId);

        return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    @PutMapping (value = "/update-profile/{userId}")
    @PreAuthorize ("hasRole('ADMIN')")
    public ResponseEntity<ProfileResponse> updateProfile (@Positive @PathVariable Long userId,
                                                          @RequestBody ProfileUpdateRequest updateDTO) {
        ProfileResponse profile = profileService.updateProfile(userId, updateDTO);

        return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    @PutMapping (value = "/update-credentials/{userId}")
    @PreAuthorize ("hasRole('ADMIN')")
    public ResponseEntity<Void> updateUserCredentials (@Positive @PathVariable Long userId,
                                                                  @RequestBody UserCredentialsUpdate updateDTO) {
        userService.updateCredentials(userId, updateDTO);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping (value = "/delete/{userId}")
    @PreAuthorize ("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Void> deleteAccountById (@Positive @PathVariable Long userId) {
        profileService.deleteAccount(userId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping (value = "/grant/{userId}")
    @PreAuthorize ("hasRole('ADMIN')")
    public ResponseEntity<Void> grantAdminAuthority (@Positive @PathVariable Long userId) {
        userService.grantAdminAuthority(userId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
