package com.nicolas.spring.security.mapper;

import com.nicolas.spring.security.dto.ProfileResponse;
import com.nicolas.spring.security.dto.ProfileUpdateRequest;
import com.nicolas.spring.security.dto.security.UserRegisterCredentials;
import com.nicolas.spring.security.entity.domain.Person;
import org.mapstruct.*;

@Mapper (componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PersonMapper {

    Person parseFromRegisterCredentials (UserRegisterCredentials dto);

    @Mapping (source = "person.age", target = "age", qualifiedByName = "handleAgeNull")
    @Mapping (source = "person.lastName", target = "lastName", qualifiedByName = "handleLastNameNull")
    @Mapping (source = "person.name", target = "name")
    @Mapping (source = "email", target = "email")
    ProfileResponse parseToResponse (Person person, String email);

    Person updatePerson (ProfileUpdateRequest dto, @MappingTarget Person person);

    @Named (value = "handleAgeNull")
    static String handleAgeNull(Integer age) {
        return age != null ? String.valueOf(age) : "Not informed";
    }

    @Named (value = "handleLastNameNull")
    static String handleLastNameNull (String lastName) {
        return lastName != null ? lastName : "Not informed";
    }
}
