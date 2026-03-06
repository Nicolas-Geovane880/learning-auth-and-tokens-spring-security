package com.nicolas.spring.security.service;

import com.nicolas.spring.security.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class PersonService {

    private final PersonRepository repository;

    public void deleteById (Long userId) {
        repository.deleteById(userId);
    }
}
