package com.stayline.booking.dtos;

import com.stayline.booking.validation.CheckOutAfterCheckIn;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

@CheckOutAfterCheckIn
public record CreateBookingRequest(
        @NotNull UUID roomId,
        @NotNull @FutureOrPresent LocalDate checkIn,
        @NotNull LocalDate checkOut) {
}
