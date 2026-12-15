package com.aias.auth.bootstrap;

import com.aias.auth.domain.AuthUser;
import com.aias.auth.repository.AuthUserRepository;
import com.aias.model.common.Roles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

/** Creates the default administrator on first startup (idempotent). */
@Component
public class AdminSeeder {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final AuthUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminSeeder(AuthUserRepository repository,
                       PasswordEncoder passwordEncoder,
                       @Value("${aias.seed.admin.username}") String username,
                       @Value("${aias.seed.admin.password}") String password) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.username = username.trim().toLowerCase(java.util.Locale.ROOT);
        this.password = password;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        repository.existsByUsername(username)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.<AuthUser>empty();
                    }
                    return Mono.fromCallable(() -> passwordEncoder.encode(password))
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(hash -> repository.save(AuthUser.create(username, hash, List.of(Roles.ADMIN))));
                })
                .subscribe(
                        saved -> log.info("Seeded default admin account '{}'", saved.getUsername()),
                        error -> log.error("Failed to seed default admin account", error),
                        () -> log.debug("Admin seeding finished"));
    }
}
