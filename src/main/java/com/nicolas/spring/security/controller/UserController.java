package com.nicolas.spring.security.controller;

import com.nicolas.spring.security.dto.UserIdentifiersDTO;
import com.nicolas.spring.security.dto.security.UserCredentialsUpdate;
import com.nicolas.spring.security.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping (value = "/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService service;

    @PutMapping (value = "/update")
    @PreAuthorize(value = "hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Void> updateCredentials (@AuthenticationPrincipal UserIdentifiersDTO identifiersDTO,
                                                   @Valid @RequestBody UserCredentialsUpdate updateDTO) {
        service.updateCredentials(identifiersDTO.userId(), updateDTO);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
