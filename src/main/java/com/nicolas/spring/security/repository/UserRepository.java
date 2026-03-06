package com.nicolas.spring.security.repository;

import com.nicolas.spring.security.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query ("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> findByEmail(@Param(value = "email") String email);

    @EntityGraph (attributePaths = {"person"})
    @Query ("SELECT u FROM User u WHERE u.id = :userId")
    Optional<User> findByIdWithPerson (@Param (value = "userId") Long userId);

    boolean existsByEmail (String email);
}
