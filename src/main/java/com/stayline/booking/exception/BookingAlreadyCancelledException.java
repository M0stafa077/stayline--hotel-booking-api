package com.stayline.booking.exception;

import com.stayline.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class BookingAlreadyCancelledException extends ApiException {

    public BookingAlreadyCancelledException() {
        super(HttpStatus.CONFLICT, "BOOKING_ALREADY_CANCELLED", "Booking is already cancelled");
    }
}
