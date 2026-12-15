package com.aias.auth.web;

import com.aias.auth.service.AuthenticationService;
import com.aias.model.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /** SPA-friendly login: JSON in, JWT access token out. */
    @PostMapping("/login")
    public Mono<ApiResponse<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        return authenticationService.login(request.username(), request.password())
                .map(result -> ApiResponse.ok("Login successful", new TokenResponse(
                        result.token().value(),
                        "Bearer",
                        result.token().expiresInSeconds(),
                        result.user().getUsername(),
                        result.user().roleList())));
    }
}
