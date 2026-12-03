package com.stayline.booking;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties("stayline.hold")
public record HoldProperties(@NotNull Duration ttl, @NotNull Duration sweepInterval) {
}
