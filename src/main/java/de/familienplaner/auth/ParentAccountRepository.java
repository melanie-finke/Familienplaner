package de.familienplaner.auth;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ParentAccountRepository extends JpaRepository<ParentAccount, Long> {

    Optional<ParentAccount> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndMemberIdNot(String username, Long memberId);
}
