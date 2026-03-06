package com.nicolas.spring.security.service;

import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.ProfileUpdateRequest;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.entity.domain.Person;
import com.nicolas.spring.security.mapper.PersonMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service @RequiredArgsConstructor
public class UserProfileService {

    private final UserService userService;

    private final PersonService personService;

    private final PersonMapper personMapper;

    private final TokenService tokenService;

    public ProfileResponse me (Long userId) {
        User userWithPerson = userService.findByIdWithPerson(userId);
        Person linkedPerson = userWithPerson.getPerson();

        return personMapper.parseToResponse(linkedPerson, userWithPerson.getEmail());
    }

    @Transactional
    public ProfileResponse updateProfile (Long userId, ProfileUpdateRequest updateDTO) {
        User userWithPerson = userService.findByIdWithPerson(userId);
        Person linkedPerson = userWithPerson.getPerson();

        personMapper.updatePerson(updateDTO, linkedPerson);

        return personMapper.parseToResponse(linkedPerson, userWithPerson.getEmail());
    }

    @Transactional
    public void deleteAccount (Long userId) {
        User user = userService.findById(userId);
        Person linkedPerson = user.getPerson();

        tokenService.deleteAllByUserId(userId);

        user.setPerson(null);
        user.setEmail("deleted_" + user.getId() + "@deleted.com");
        user.setPassword("deleted");
        user.setDeletedAt(Instant.now());
        user.setActive(false);
        userService.update(user);

        personService.deleteById(linkedPerson.getId());
    }
}
