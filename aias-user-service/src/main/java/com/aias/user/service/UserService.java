package com.aias.user.service;

import com.aias.model.common.PageResponse;
import com.aias.model.dto.CreateUserRequest;
import com.aias.model.dto.UpdateUserRequest;
import com.aias.model.dto.UserDTO;
import com.aias.user.domain.UserEntity;
import com.aias.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;

@Service
public class UserService {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public Mono<PageResponse<UserDTO>> list(String search, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String term = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        String pattern = "%" + term + "%";

        Mono<java.util.List<UserDTO>> items = repository
                .search(pattern, safeSize, (long) safePage * safeSize)
                .map(UserService::toDto)
                .collectList();
        Mono<Long> total = repository.countSearch(pattern);

        return Mono.zip(items, total)
                .map(tuple -> PageResponse.of(tuple.getT1(), safePage, safeSize, tuple.getT2()));
    }

    public Mono<UserDTO> get(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.defer(() -> UserService.<UserEntity>notFound(id)))
                .map(UserService::toDto);
    }

    public Mono<UserDTO> create(CreateUserRequest request) {
        String username = request.username().trim().toLowerCase(Locale.ROOT);
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        return repository.existsByUsername(username)
                .filter(Boolean::booleanValue)
                .flatMap(taken -> UserService.<UserDTO>conflict("Username '" + username + "' is already taken"))
                .switchIfEmpty(Mono.defer(() -> repository.existsByEmail(email)
                        .filter(Boolean::booleanValue)
                        .flatMap(taken -> UserService.<UserDTO>conflict("Email '" + email + "' is already in use"))
                        .switchIfEmpty(Mono.defer(() -> {
                            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
                            UserEntity entity = new UserEntity();
                            entity.setUsername(username);
                            entity.setEmail(email);
                            entity.setFullName(request.fullName().trim());
                            entity.setRole(request.role());
                            entity.setStatus(request.status());
                            entity.setCreatedAt(now);
                            entity.setUpdatedAt(now);
                            return repository.save(entity).map(UserService::toDto);
                        }))));
    }

    public Mono<UserDTO> update(Long id, UpdateUserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        return repository.findById(id)
                .switchIfEmpty(Mono.defer(() -> UserService.<UserEntity>notFound(id)))
                .flatMap(existing -> repository.existsByEmailAndIdNot(email, id)
                        .filter(Boolean::booleanValue)
                        .flatMap(taken -> UserService.<UserDTO>conflict("Email '" + email + "' is already in use"))
                        .switchIfEmpty(Mono.defer(() -> {
                            existing.setEmail(email);
                            existing.setFullName(request.fullName().trim());
                            existing.setRole(request.role());
                            existing.setStatus(request.status());
                            existing.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));
                            return repository.save(existing).map(UserService::toDto);
                        })));
    }

    public Mono<Void> delete(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.defer(() -> UserService.<UserEntity>notFound(id)))
                .flatMap(repository::delete);
    }

    private static <T> Mono<T> notFound(Long id) {
        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "User " + id + " was not found"));
    }

    private static <T> Mono<T> conflict(String message) {
        return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT, message));
    }

    private static UserDTO toDto(UserEntity e) {
        return new UserDTO(
                e.getId(),
                e.getUsername(),
                e.getEmail(),
                e.getFullName(),
                e.getRole(),
                e.getStatus(),
                e.getCreatedAt() == null ? null : e.getCreatedAt().toInstant(ZoneOffset.UTC),
                e.getUpdatedAt() == null ? null : e.getUpdatedAt().toInstant(ZoneOffset.UTC));
    }
}
