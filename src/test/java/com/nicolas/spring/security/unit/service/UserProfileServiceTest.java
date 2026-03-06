package com.nicolas.spring.security.unit.service;

import com.nicolas.spring.security.EntityMock;
import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.ProfileUpdateRequest;
import com.nicolas.spring.security.dto.UserIdentifiersDTO;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.entity.domain.Person;
import com.nicolas.spring.security.mapper.PersonMapper;
import com.nicolas.spring.security.service.PersonService;
import com.nicolas.spring.security.service.TokenService;
import com.nicolas.spring.security.service.UserProfileService;
import com.nicolas.spring.security.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class UserProfileServiceTest {

    @InjectMocks
    private UserProfileService service;

    @Mock
    private UserService userService;

    @Mock
    private PersonMapper personMapper;

    @Mock
    private TokenService tokenService;

    @Mock
    private PersonService personService;

    private final EntityMock entityMock = new EntityMock();

    @Test
    @DisplayName ("Should shows the profile when user is authenticated")
    void me() {
        User user = entityMock.getUser();
        ProfileResponse expectedResponse = entityMock.getPersonResponse();
        UserIdentifiersDTO identifiersDTO = entityMock.getUserIdentifiersDTO();

        when(personMapper.parseToResponse(any(Person.class), anyString())).thenReturn(expectedResponse);
        when(userService.findByIdWithPerson(anyLong())).thenReturn(user);

        ProfileResponse profile = service.me(identifiersDTO.userId());

        Assertions.assertNotNull(profile);
        Assertions.assertEquals(profile.email(), expectedResponse.email());
        Assertions.assertEquals(profile.name(), expectedResponse.name());

        verify(personMapper).parseToResponse(any(Person.class), anyString());
        verify(userService).findByIdWithPerson(anyLong());
    }

    @Test
    @DisplayName ("Should update the profile successfully")
    void updateProfile() {
        User user = entityMock.getUser();
        Person updatedPerson = entityMock.getUpdatedPerson();
        ProfileResponse expectedResponse = entityMock.getUpdatedPersonResponse();
        ProfileUpdateRequest updateDTO = entityMock.getPersonUpdateRequest();
        UserIdentifiersDTO identifiersDTO = entityMock.getUserIdentifiersDTO();

        when(userService.findByIdWithPerson(anyLong())).thenReturn(user);
        when(personMapper.parseToResponse(any(Person.class), anyString())).thenReturn(expectedResponse);
        when(personMapper.updatePerson(any(ProfileUpdateRequest.class), any(Person.class))).thenReturn(updatedPerson);

        ProfileResponse updatedProfile = service.updateProfile(identifiersDTO.userId(), updateDTO);

        Assertions.assertNotNull(updatedProfile);
        Assertions.assertEquals(updatedProfile.name(), expectedResponse.name());
        Assertions.assertEquals(updatedProfile.lastName(), expectedResponse.lastName());

        verify(userService).findByIdWithPerson(anyLong());
        verify(personMapper).updatePerson(any(ProfileUpdateRequest.class), any(Person.class));
    }

    @Test
    @DisplayName ("Should delete the account (hard delete on the person and refresh tokens, soft on the user)")
    void deleteAccount () {
        User fakeUser = entityMock.getUser();
        fakeUser.setId(1L);
        Person fakeLinkedPerson = fakeUser.getPerson();
        fakeLinkedPerson.setId(1L);

        UserIdentifiersDTO fakeIdentifiersDTO = entityMock.getUserIdentifiersDTO();

        when(userService.findById(anyLong())).thenReturn(fakeUser);

        service.deleteAccount(fakeIdentifiersDTO.userId());

        User deletedUser = userService.findById(fakeUser.getId());

        Assertions.assertNull(deletedUser.getPerson());
        //Delete email pattern (deleted_(fakeUser id)@deleted.com
        Assertions.assertEquals("deleted_1@deleted.com", deletedUser.getEmail());
        Assertions.assertEquals("deleted", deletedUser.getPassword());
        Assertions.assertFalse(fakeUser.isActive());
        Assertions.assertNotNull(deletedUser.getDeletedAt());

        verify(userService).update(fakeUser);
        verify(tokenService).deleteAllByUserId(fakeUser.getId());
        verify(personService).deleteById(fakeLinkedPerson.getId());
    }
}