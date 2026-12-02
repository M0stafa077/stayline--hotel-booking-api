package com.stayline.security;

import com.stayline.user.enums.Role;

import java.util.UUID;

public record AuthenticatedUser(UUID id, String email, Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
