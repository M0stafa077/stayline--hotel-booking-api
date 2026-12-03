package com.stayline.booking.exception;

import com.stayline.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class BookingAlreadyConfirmedException extends ApiException {

    public BookingAlreadyConfirmedException() {
        super(HttpStatus.CONFLICT, "BOOKING_ALREADY_CONFIRMED", "Booking is already confirmed");
    }
}
