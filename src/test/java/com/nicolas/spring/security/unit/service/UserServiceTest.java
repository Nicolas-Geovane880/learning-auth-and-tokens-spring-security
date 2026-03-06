package com.nicolas.spring.security.unit.service;

import com.nicolas.spring.security.EntityMock;
import com.nicolas.spring.security.dto.UserIdentifiersDTO;
import com.nicolas.spring.security.dto.security.UserCredentialsUpdate;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.repository.UserRepository;
import com.nicolas.spring.security.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith (MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService service;

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private final EntityMock entityMock = new EntityMock();

    @Test
    @DisplayName (value = "Should throw 'UsernameNotFoundException' when the username is not found")
    void throwsExceptionWhenNotFound () {
        String expectedMessage = "Email 'non existing' not found";
        String usernameNonExisting = "non existing";

        when(repository.findByEmail(usernameNonExisting)).thenReturn(Optional.empty());

        UsernameNotFoundException ex = Assertions.assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername(usernameNonExisting));
        Assertions.assertEquals(expectedMessage, ex.getMessage());
    }

    @Test
    @DisplayName ("Should update the user credentials")
    void updateCredentials () {
        User fakeUser = entityMock.getUser();
        fakeUser.setId(1L);

        UserCredentialsUpdate fakeUpdateDTO = entityMock.getUserCredentialsUpdate();
        UserIdentifiersDTO identifierDTO = entityMock.getUserIdentifiersDTO();

        when(repository.findById(anyLong())).thenReturn(Optional.of(fakeUser));
        when(passwordEncoder.encode(anyString())).thenReturn("UpdatedEncodedPassword123");

        service.updateCredentials(identifierDTO.userId(), fakeUpdateDTO);

        User updatedUser = service.findById(fakeUser.getId());

        Assertions.assertEquals(fakeUpdateDTO.email(), updatedUser.getEmail());
        Assertions.assertEquals("UpdatedEncodedPassword123", updatedUser.getPassword());

        verify(passwordEncoder).encode(anyString());
        verify(repository, times(2)).findById(fakeUser.getId());
    }
}