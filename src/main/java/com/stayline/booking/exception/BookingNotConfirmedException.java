package com.stayline.booking.exception;

import com.stayline.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class BookingNotConfirmedException extends ApiException {

    public BookingNotConfirmedException() {
        super(HttpStatus.CONFLICT, "BOOKING_NOT_CONFIRMED", "Booking is not confirmed");
    }
}
