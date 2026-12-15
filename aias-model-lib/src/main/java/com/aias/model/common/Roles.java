package com.aias.model.common;

import java.util.Set;

/** Role names used across the platform. */
public final class Roles {
    public static final String ADMIN = "ROLE_ADMIN";
    public static final String MANAGER = "ROLE_MANAGER";
    public static final String USER = "ROLE_USER";
    public static final Set<String> ALL = Set.of(ADMIN, MANAGER, USER);

    private Roles() {
    }
}
