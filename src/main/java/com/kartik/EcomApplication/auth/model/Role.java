package com.kartik.EcomApplication.auth.model;

import lombok.RequiredArgsConstructor;

import java.util.Set;

@RequiredArgsConstructor
public enum Role {
    USER(Set.of(Permissions.READ)),
    ADMIN(Set.of(Permissions.READ, Permissions.WRITE, Permissions.DELETE));

    private final Set<Permissions> permissions;

    public Set<Permissions> getPermissions() {
        return permissions;
    }
}
