package com.nicolas.spring.security.repository;

import com.nicolas.spring.security.entity.domain.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {

}
