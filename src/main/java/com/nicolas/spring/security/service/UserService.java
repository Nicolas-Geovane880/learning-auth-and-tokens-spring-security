package com.nicolas.spring.security.service;

import com.nicolas.spring.security.dto.UserIdentifiersDTO;
import com.nicolas.spring.security.dto.security.UserCredentialsUpdate;
import com.nicolas.spring.security.dto.security.UserRegisterCredentials;
import com.nicolas.spring.security.entity.Role;
import com.nicolas.spring.security.entity.User;
import com.nicolas.spring.security.entity.domain.Person;
import com.nicolas.spring.security.exception.ElementNotFoundException;
import com.nicolas.spring.security.exception.IllegalRegisterException;
import com.nicolas.spring.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Optional;

import static com.nicolas.spring.security.constant.ErrorMessage.*;

@Service @RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository repository;

    private final RoleService roleService;

    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Optional<User> optUser = repository.findByEmail(email);

        if (optUser.isPresent()) return optUser.get();

        throw new UsernameNotFoundException(EMAIL_NOT_FOUND.formatted(email));
    }

    public User findByIdWithPerson (Long userId) {
        return repository.findByIdWithPerson(userId)
                .orElseThrow(() -> new ElementNotFoundException(USER_NOT_FOUND));
    }

    public User findById (Long userId) {
        return repository.findById(userId)
                .orElseThrow(() -> new ElementNotFoundException(USER_NOT_FOUND));
    }

    public void save (UserRegisterCredentials registerDTO, Person person) {
        checkIfEmailIsAlreadyInUse(registerDTO.email());

        Role defaultRole = roleService.findByDescription("ROLE_USER");
        String encodePassword = passwordEncoder.encode(registerDTO.password());

        User user = User.builder()
                .email(registerDTO.email())
                .password(encodePassword)
                .createdAt(Instant.now())
                .person(person)
                .roles(new ArrayList<>())
                .build();
        user.getRoles().add(defaultRole);

        repository.save(user);
    }

    @Transactional
    public void updateCredentials (Long userId, UserCredentialsUpdate updateDTO) {
        User user = findById(userId);

        String currentEmail = user.getEmail();
        String newEmail = updateDTO.email();

        if (newEmail != null && !currentEmail.equals(newEmail)) {
            checkIfEmailIsAlreadyInUse(newEmail);
        }

        user.setEmail(newEmail);

        String currentPassword = user.getPassword();
        String rawNewPassword = updateDTO.password();

        if (rawNewPassword != null && !passwordEncoder.matches(rawNewPassword, currentPassword)) {
            user.setPassword(passwordEncoder.encode(rawNewPassword));
        }

        update(user);
    }

    @Transactional
    public void grantAdminAuthority (Long userId) {
        User user = findById(userId);

        Role adminRole = roleService.findByDescription("ROLE_ADMIN");

        if (user.getRoles().contains(adminRole)) return;

        user.getRoles().add(adminRole);
    }

    public void update (User user) {
        repository.save(user);
    }

    private void checkIfEmailIsAlreadyInUse (String email) {
        if (repository.existsByEmail(email)) throw new IllegalRegisterException(EMAIL_ALREADY_IN_USE);
    }
}
