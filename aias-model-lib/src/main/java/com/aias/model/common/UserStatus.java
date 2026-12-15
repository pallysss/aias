package com.aias.model.common;

import java.util.Set;

/** Allowed values of a user's status. */
public final class UserStatus {
    public static final String ACTIVE = "ACTIVE";
    public static final String INACTIVE = "INACTIVE";
    public static final String SUSPENDED = "SUSPENDED";
    public static final Set<String> ALL = Set.of(ACTIVE, INACTIVE, SUSPENDED);

    private UserStatus() {
    }
}
