package com.nicolas.spring.security.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity @Getter @Setter
@EqualsAndHashCode (of = "id") @Builder @NoArgsConstructor
@AllArgsConstructor @Table(name = "refresh_token")
public class RefreshToken {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "user_id", referencedColumnName = "id")
    private User user;

    @Column (name = "refresh_token", nullable = false, unique = true)
    private String refreshToken;

    @Column (name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column (name = "is_revoked", nullable = false)
    private boolean isRevoked = false;

    @Column (name = "is_used", nullable = false)
    private boolean isUsed = false;

    public RefreshToken (User user, String refreshToken, Instant expiresAt) {
        this.user = user;
        this.refreshToken = refreshToken;
        this.expiresAt = expiresAt;
    }

    public boolean isExpired () {
        return Instant.now().isAfter(expiresAt);
    }
}
