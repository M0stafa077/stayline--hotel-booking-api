package com.stayline.booking.dtos;

import com.stayline.booking.BookingFee;
import com.stayline.booking.enums.FeeType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record BookingFeeDto(UUID id, UUID bookingId, FeeType type, BigDecimal amount, Instant createdAt) {

    public static BookingFeeDto of(BookingFee fee) {
        return new BookingFeeDto(fee.getId(), fee.getBooking().getId(), fee.getType(), fee.getAmount(), fee.getCreatedAt());
    }
}
