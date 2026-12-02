package com.stayline.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties("stayline.jwt")
public record JwtProperties(
        @NotBlank(message = "set STAYLINE_JWT_SECRET") @Size(min = 32, message = "STAYLINE_JWT_SECRET needs at least 32 characters") String secret,
        @NotNull Duration ttl) {
}
