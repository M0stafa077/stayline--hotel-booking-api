package com.stayline.booking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class HoldExpiryQueue {

    private static final String KEY = "stayline:holds";

    private final StringRedisTemplate redis;

    public void addAfterCommit(UUID id, Instant expiresAt) {
        afterCommit(() -> redis.opsForZSet().add(KEY, id.toString(), expiresAt.toEpochMilli()));
    }

    public void removeAfterCommit(UUID id) {
        afterCommit(() -> redis.opsForZSet().remove(KEY, id.toString()));
    }

    public List<UUID> takeDue(int limit) {
        try {
            Set<String> due = redis.opsForZSet()
                    .rangeByScore(KEY, Double.NEGATIVE_INFINITY, Instant.now().toEpochMilli(), 0, limit);
            if (due == null || due.isEmpty()) {
                return List.of();
            }
            return due.stream()
                    .filter(id -> Long.valueOf(1).equals(redis.opsForZSet().remove(KEY, id)))
                    .map(UUID::fromString)
                    .toList();
        } catch (DataAccessException ex) {
            log.warn("Could not read due holds from Redis: {}", ex.getMessage());
            return List.of();
        }
    }

    private void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    action.run();
                } catch (DataAccessException ex) {
                    log.warn("Could not update holds in Redis: {}", ex.getMessage());
                }
            }
        });
    }
}
