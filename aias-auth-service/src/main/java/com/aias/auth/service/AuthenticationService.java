package com.aias.auth.service;

import com.aias.auth.domain.AuthUser;
import com.aias.auth.repository.AuthUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class AuthenticationService {

    public record LoginResult(AuthUser user, JwtTokenService.IssuedToken token) {
    }

    private final AuthUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;

    public AuthenticationService(AuthUserRepository repository,
                                 PasswordEncoder passwordEncoder,
                                 JwtTokenService tokenService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    /**
     * Verifies the credentials and issues a token. BCrypt and RSA signing are CPU bound, so they run on the
     * bounded-elastic scheduler to keep the Netty event loop free.
     */
    public Mono<LoginResult> login(String username, String rawPassword) {
        String normalized = username == null ? "" : username.trim().toLowerCase(java.util.Locale.ROOT);
        return repository.findByUsername(normalized)
                .filter(AuthUser::isEnabled)
                .flatMap(user -> Mono.fromCallable(() -> passwordEncoder.matches(rawPassword, user.getPasswordHash()))
                        .subscribeOn(Schedulers.boundedElastic())
                        .filter(Boolean::booleanValue)
                        .flatMap(ok -> Mono.fromCallable(() -> new LoginResult(user, tokenService.issue(user)))
                                .subscribeOn(Schedulers.boundedElastic())))
                .switchIfEmpty(Mono.defer(() -> Mono.error(
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"))));
    }
}
