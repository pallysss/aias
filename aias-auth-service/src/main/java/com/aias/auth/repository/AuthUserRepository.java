package com.aias.auth.repository;

import com.aias.auth.domain.AuthUser;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface AuthUserRepository extends ReactiveCrudRepository<AuthUser, Long> {

    Mono<AuthUser> findByUsername(String username);

    Mono<Boolean> existsByUsername(String username);
}
