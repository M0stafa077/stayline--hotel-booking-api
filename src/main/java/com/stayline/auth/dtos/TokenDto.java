package com.stayline.auth.dtos;

import java.time.Instant;

public record TokenDto(String accessToken, String tokenType, Instant expiresAt) {
}
