package com.stayline.booking.exception;

import com.stayline.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class HoldExpiredException extends ApiException {

    public HoldExpiredException() {
        super(HttpStatus.CONFLICT, "HOLD_EXPIRED", "Hold has expired");
    }
}
