package com.aias.user.web;

import com.aias.model.common.ApiResponse;
import com.aias.model.common.PageResponse;
import com.aias.model.dto.CreateUserRequest;
import com.aias.model.dto.UpdateUserRequest;
import com.aias.model.dto.UserDTO;
import com.aias.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public Mono<ApiResponse<PageResponse<UserDTO>>> list(
            @RequestParam(name = "search", defaultValue = "") String search,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return userService.list(search, page, size).map(ApiResponse::ok);
    }

    @GetMapping("/{id}")
    public Mono<ApiResponse<UserDTO>> get(@PathVariable("id") Long id) {
        return userService.get(id).map(ApiResponse::ok);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<UserDTO>> create(@Valid @RequestBody CreateUserRequest request) {
        return userService.create(request).map(user -> ApiResponse.ok("User created successfully", user));
    }

    @PutMapping("/{id}")
    public Mono<ApiResponse<UserDTO>> update(@PathVariable("id") Long id,
                                             @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request).map(user -> ApiResponse.ok("User updated successfully", user));
    }

    @DeleteMapping("/{id}")
    public Mono<ApiResponse<Void>> delete(@PathVariable("id") Long id) {
        return userService.delete(id)
                .then(Mono.fromSupplier(() -> ApiResponse.<Void>ok("User deleted successfully", null)));
    }
}
