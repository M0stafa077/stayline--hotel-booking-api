package com.stayline.booking;

import com.stayline.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component("bookingAccess")
@RequiredArgsConstructor
public class BookingAccess {

    private final BookingRepository bookings;

    @Transactional(readOnly = true)
    public boolean isOwner(UUID id, AuthenticatedUser user) {
        return user != null && bookings.existsByIdAndUserId(id, user.id());
    }
}
