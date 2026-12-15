package com.aias.user.repository;

import com.aias.user.domain.UserEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveCrudRepository<UserEntity, Long> {

    Mono<Boolean> existsByUsername(String username);

    Mono<Boolean> existsByEmail(String email);

    Mono<Boolean> existsByEmailAndIdNot(String email, Long id);

    /** {@code pattern} is a lower-cased LIKE pattern such as {@code %alice%}. */
    @Query("""
            SELECT * FROM users
            WHERE LOWER(username) LIKE :pattern
               OR LOWER(email) LIKE :pattern
               OR LOWER(full_name) LIKE :pattern
            ORDER BY id ASC
            LIMIT :limit OFFSET :offset
            """)
    Flux<UserEntity> search(@Param("pattern") String pattern,
                            @Param("limit") int limit,
                            @Param("offset") long offset);

    @Query("""
            SELECT COUNT(*) FROM users
            WHERE LOWER(username) LIKE :pattern
               OR LOWER(email) LIKE :pattern
               OR LOWER(full_name) LIKE :pattern
            """)
    Mono<Long> countSearch(@Param("pattern") String pattern);
}
