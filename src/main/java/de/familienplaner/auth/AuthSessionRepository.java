package de.familienplaner.auth;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {

    Optional<AuthSession> findByTokenHash(String tokenHash);

    @Modifying
    @Query("delete from AuthSession s where s.memberId = :memberId")
    int deleteAllByMemberId(Long memberId);

    @Modifying
    @Query("delete from AuthSession s where s.tokenHash = :tokenHash")
    int deleteByTokenHash(String tokenHash);
}
