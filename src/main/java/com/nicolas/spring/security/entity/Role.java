package com.nicolas.spring.security.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;

@Entity @Getter @Setter @EqualsAndHashCode (of = "description")
@AllArgsConstructor @Builder @NoArgsConstructor @Table (name = "role")
public class Role implements GrantedAuthority {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "description", nullable = false, unique = true)
    private String description;

    @Override
    public String getAuthority() {
        return this.description;
    }
}
