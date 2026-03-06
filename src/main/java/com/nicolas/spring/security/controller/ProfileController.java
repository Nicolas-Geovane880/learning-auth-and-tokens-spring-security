package com.nicolas.spring.security.controller;

import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.ProfileUpdateRequest;
import com.nicolas.spring.security.dto.UserIdentifiersDTO;
import com.nicolas.spring.security.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping (value = "api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserProfileService userProfileService;

    @GetMapping (value = "/me")
    @PreAuthorize (value = "hasRole('USER')")
    public ResponseEntity<ProfileResponse> me (@AuthenticationPrincipal UserIdentifiersDTO dto) {
        ProfileResponse profile = userProfileService.me(dto.userId());

        return new ResponseEntity<>(profile, HttpStatus.OK);
    }

    @PutMapping (value = "/update")
    @PreAuthorize (value = "hasRole('USER')")
    public ResponseEntity<ProfileResponse> update (@AuthenticationPrincipal UserIdentifiersDTO identifiersDTO,
                                                   @Valid @RequestBody ProfileUpdateRequest updateRequestDTO) {
        ProfileResponse updatedProfile = userProfileService.updateProfile(identifiersDTO.userId(), updateRequestDTO);

        return new ResponseEntity<>(updatedProfile, HttpStatus.OK);
    }

    @DeleteMapping (value = "/delete")
    @PreAuthorize (value = "hasRole('USER')")
    public ResponseEntity<Void> delete (@AuthenticationPrincipal UserIdentifiersDTO identifiersDTO) {
        userProfileService.deleteAccount(identifiersDTO.userId());

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
