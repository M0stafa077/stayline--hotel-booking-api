package com.stayline.booking.dtos;

import com.stayline.booking.Booking;
import com.stayline.booking.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record BookingDto(
        UUID id,
        UUID roomId,
        UUID userId,
        LocalDate checkIn,
        LocalDate checkOut,
        BigDecimal pricePerNight,
        BookingStatus status,
        Instant createdAt,
        Instant expiresAt) {

    public static BookingDto of(Booking booking) {
        return new BookingDto(
                booking.getId(),
                booking.getRoom().getId(),
                booking.getUser().getId(),
                booking.getCheckIn(),
                booking.getCheckOut(),
                booking.getPricePerNight(),
                booking.getStatus(),
                booking.getCreatedAt(),
                booking.getExpiresAt());
    }
}
