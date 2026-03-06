package com.nicolas.spring.security.entity;

import com.nicolas.spring.security.entity.domain.Person;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Entity @Getter @Setter @EqualsAndHashCode (of = "id") @Builder
@AllArgsConstructor @NoArgsConstructor @Table (name = "users")
public class User implements UserDetails {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (name = "email", unique = true, nullable = false)
    private String email;

    @Column (name = "password", nullable = false)
    private String password;

    @OneToOne (cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn (name = "person_id")
    private Person person;

    @Builder.Default
    @Column (name = "account_non_expired", nullable = false)
    private Boolean accountNonExpired = true;

    @Builder.Default
    @Column (name = "account_non_locked", nullable = false)
    private Boolean accountNonLocked = true;

    @Builder.Default
    @Column (name = "credentials_non_expired", nullable = false)
    private Boolean credentialsNonExpired = true;

    @Builder.Default
    @Column (name = "enabled", nullable = false)
    private Boolean enabled = true;

    @ManyToMany (fetch = FetchType.EAGER)
    @JoinTable (name = "user_role",
                joinColumns = {@JoinColumn (name = "id_user")},
                inverseJoinColumns = {@JoinColumn (name = "id_role")})
    private List<Role> roles = new ArrayList<>();

    @CreationTimestamp
    @Column (name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Builder.Default
    @Column (name = "active", nullable = false)
    private boolean active = true;

    @Column (name = "deleted_at")
    private Instant deletedAt;

    public User (String email, String password, Instant createdAt, Person person) {
        this.email = email;
        this.password = password;
        this.roles = new ArrayList<>();
        this.createdAt = createdAt;
        this.person = person;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getDescription()))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return this.accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        return this.accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return this.credentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
}
