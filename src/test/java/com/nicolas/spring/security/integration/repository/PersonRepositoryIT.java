package com.nicolas.spring.security.integration.repository;

import com.nicolas.spring.security.entity.domain.Person;
import com.nicolas.spring.security.repository.PersonRepository;
import com.nicolas.spring.security.EntityMock;
import com.nicolas.spring.security.IntegrationTestConfig;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

@DataJpaTest
@AutoConfigureTestDatabase (replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles ("test")
public class PersonRepositoryIT extends IntegrationTestConfig {

    @Autowired
    private PersonRepository repository;

    @Autowired
    private EntityManager manager;

    private final EntityMock entityMock = new EntityMock();

    @BeforeEach
    void setUp () {
        repository.deleteAll();
    }

    @Test
    @DisplayName(value = "Should save the person in the database successfully")
    void save () {
        Person saved = repository.save(entityMock.getPerson());

        manager.flush();
        manager.clear();

        Optional<Person> optPerson = repository.findById(saved.getId());

        Assertions.assertTrue(optPerson.isPresent());
        Assertions.assertEquals(saved.getName(), optPerson.get().getName());
        Assertions.assertEquals(saved.getLastName(), optPerson.get().getLastName());
    }

    @Test
    @DisplayName ("Should find the person by id successfully")
    void findById () {
        Person saved = repository.save(entityMock.getPerson());

        manager.flush();
        manager.clear();

        Optional<Person> optPerson = repository.findById(saved.getId());

        Assertions.assertTrue(optPerson.isPresent());
        Assertions.assertEquals(saved.getName(), optPerson.get().getName());
        Assertions.assertEquals(saved.getLastName(), optPerson.get().getLastName());
    }

    @Test
    @DisplayName (value = "Should update the person successfully")
    void update () {
        Person saved = repository.save(entityMock.getPerson());

        String updatedName = "Updated name";
        String updatedLastName = "Updated last name";

        saved.setName(updatedName);
        saved.setLastName(updatedLastName);

        repository.save(saved);

        manager.flush();
        manager.clear();

        Optional<Person> optPerson = repository.findById(saved.getId());

        Assertions.assertTrue(optPerson.isPresent());
        Assertions.assertEquals(updatedName, optPerson.get().getName());
        Assertions.assertEquals(updatedLastName, optPerson.get().getLastName());
    }

    @Test
    @DisplayName ("Should delete the person successfully")
    void delete () {
        Person requested = entityMock.getPerson();

        Person saved = repository.save(requested);

        repository.deleteById(saved.getId());

        manager.flush();
        manager.clear();

        Optional<Person> optPerson = repository.findById(saved.getId());

        Assertions.assertTrue(optPerson.isEmpty());
    }
}
