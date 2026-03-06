package com.nicolas.spring.security.unit.mapper;

import com.nicolas.spring.security.EntityMock;
import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.security.UserRegisterCredentials;
import com.nicolas.spring.security.entity.domain.Person;
import com.nicolas.spring.security.mapper.PersonMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class PersonMapperTest {

    private final PersonMapper mapper = Mappers.getMapper(PersonMapper.class);

    private final EntityMock entityMock = new EntityMock();

    @Test
    void parseFromRegisterCredentials() {
        UserRegisterCredentials fakeDTO = entityMock.getUserRegisterCredentials();

        Person person = mapper.parseFromRegisterCredentials(fakeDTO);

        Assertions.assertEquals(person.getName(), fakeDTO.name());
        Assertions.assertEquals(person.getAge(), fakeDTO.age());
    }

    @Test
    void parseToResponse() {
        Person fakePerson = entityMock.getPerson();
        fakePerson.setLastName(null);

        ProfileResponse personResponse = mapper.parseToResponse(fakePerson, null);

        Assertions.assertEquals(fakePerson.getName(), personResponse.name());
        Assertions.assertEquals(String.valueOf(fakePerson.getAge()), personResponse.age());
        Assertions.assertEquals("Not informed", personResponse.lastName());
    }
}