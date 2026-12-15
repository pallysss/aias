package com.aias.auth.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Table("auth_users")
public class AuthUser {

    @Id
    private Long id;

    @Column("username")
    private String username;

    @Column("password_hash")
    private String passwordHash;

    /** Comma separated role names, e.g. "ROLE_ADMIN,ROLE_USER". */
    @Column("roles")
    private String roles;

    @Column("enabled")
    private boolean enabled;

    @Column("created_at")
    private LocalDateTime createdAt;

    public AuthUser() {
    }

    public static AuthUser create(String username, String passwordHash, List<String> roles) {
        AuthUser u = new AuthUser();
        u.username = username;
        u.passwordHash = passwordHash;
        u.roles = String.join(",", roles);
        u.enabled = true;
        u.createdAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
        return u;
    }

    public List<String> roleList() {
        if (roles == null || roles.isBlank()) {
            return List.of();
        }
        return Arrays.stream(roles.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRoles() { return roles; }
    public void setRoles(String roles) { this.roles = roles; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
