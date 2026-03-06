package com.nicolas.spring.security.service;

import com.nicolas.spring.security.entity.Role;
import com.nicolas.spring.security.exception.ElementNotFoundException;
import com.nicolas.spring.security.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.nicolas.spring.security.constant.ErrorMessage.ROLE_NOT_FOUND;

@Service @RequiredArgsConstructor
public class RoleService {

    private final RoleRepository repository;

    public Role findByDescription (String description) {
        return repository.findByDescription(description)
                .orElseThrow(() -> new ElementNotFoundException(ROLE_NOT_FOUND));
    }
}
