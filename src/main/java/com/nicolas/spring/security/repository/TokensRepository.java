package com.nicolas.spring.security.repository;

import com.nicolas.spring.security.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TokensRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByRefreshToken (String refreshToken);

    void deleteByUserId (Long userId);

    @Modifying (clearAutomatically = true)
    @Query ("UPDATE RefreshToken rt SET isRevoked = true WHERE rt.user.id = :userId")
    void revokeAllByUserId (@Param (value = "userId") Long userId);

    @Modifying (clearAutomatically = true)
    @Query ("DELETE FROM RefreshToken rt WHERE rt.user.id = :userId")
    void deleteAllByUserId (@Param (value = "userId") Long userId);

    @Query ("SELECT COUNT(*) FROM RefreshToken rt WHERE rt.user.id = :userId")
    int countByUserId (@Param (value = "userId") Long userId);

    List<RefreshToken> findAllByUserId (Long userId);
}
