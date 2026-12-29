package com.lockin.api.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByApiToken(String apiToken);

    boolean existsByEmailIgnoreCase(String email);
}
