package com.aias.auth.web;

import com.aias.auth.service.AuthenticationService;
import com.aias.auth.service.JwtTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

/** Standards-shaped OAuth2 endpoints: the token endpoint (password grant) and the JWK Set. */
@RestController
public class OAuth2Controller {

    private final AuthenticationService authenticationService;
    private final JwtTokenService tokenService;

    public OAuth2Controller(AuthenticationService authenticationService, JwtTokenService tokenService) {
        this.authenticationService = authenticationService;
        this.tokenService = tokenService;
    }

    @PostMapping(value = "/oauth2/token", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public Mono<ResponseEntity<Map<String, Object>>> token(ServerWebExchange exchange) {
        return exchange.getFormData().flatMap(form -> handleTokenRequest(form));
    }

    private Mono<ResponseEntity<Map<String, Object>>> handleTokenRequest(MultiValueMap<String, String> form) {
        String grantType = form.getFirst("grant_type");
        if (!"password".equals(grantType)) {
            return Mono.just(oauthError(HttpStatus.BAD_REQUEST, "unsupported_grant_type",
                    "Only the 'password' grant type is supported"));
        }
        String username = form.getFirst("username");
        String password = form.getFirst("password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Mono.just(oauthError(HttpStatus.BAD_REQUEST, "invalid_request",
                    "Parameters 'username' and 'password' are required"));
        }
        return authenticationService.login(username, password)
                .map(result -> {
                    Map<String, Object> body = new LinkedHashMap<>();
                    body.put("access_token", result.token().value());
                    body.put("token_type", "Bearer");
                    body.put("expires_in", result.token().expiresInSeconds());
                    ResponseEntity<Map<String, Object>> ok = ResponseEntity.ok()
                            .header("Cache-Control", "no-store")
                            .body(body);
                    return ok;
                })
                .onErrorResume(ResponseStatusException.class, ex -> Mono.just(
                        oauthError(HttpStatus.UNAUTHORIZED, "invalid_grant", "Invalid username or password")));
    }

    @GetMapping(value = "/.well-known/jwks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<Map<String, Object>> jwks() {
        return Mono.just(tokenService.publicJwkSet());
    }

    private static ResponseEntity<Map<String, Object>> oauthError(HttpStatus status, String error, String description) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", error);
        body.put("error_description", description);
        return ResponseEntity.status(status).body(body);
    }
}
