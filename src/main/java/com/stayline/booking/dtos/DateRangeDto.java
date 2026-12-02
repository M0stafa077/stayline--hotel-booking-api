package com.stayline.booking.dtos;

import com.stayline.booking.Booking;

import java.time.LocalDate;

public record DateRangeDto(LocalDate checkIn, LocalDate checkOut) {

    public static DateRangeDto of(Booking booking) {
        return new DateRangeDto(booking.getCheckIn(), booking.getCheckOut());
    }
}
