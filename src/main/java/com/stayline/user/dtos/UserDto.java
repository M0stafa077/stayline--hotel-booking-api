package com.stayline.user.dtos;

import com.stayline.user.Role;
import com.stayline.user.User;

import java.time.Instant;
import java.util.UUID;

public record UserDto(UUID id, String email, String firstName, String lastName, Role role, Instant createdAt) {

    public static UserDto of(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole(), user.getCreatedAt());
    }
}
