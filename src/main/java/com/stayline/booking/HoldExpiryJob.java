package com.stayline.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class HoldExpiryJob {

    private static final int BATCH_SIZE = 100;

    private final HoldExpiryQueue queue;

    private final BookingRepository bookings;

    @Transactional
    @Scheduled(fixedDelayString = "${stayline.hold.sweep-interval}")
    public void expireDueHolds() {
        List<UUID> due = queue.takeDue(BATCH_SIZE);
        if (!due.isEmpty()) {
            bookings.expireDueHolds(due);
        }
    }
}
