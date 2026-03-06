package com.nicolas.spring.security.repository;

import com.nicolas.spring.security.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByDescription (String description);
}
