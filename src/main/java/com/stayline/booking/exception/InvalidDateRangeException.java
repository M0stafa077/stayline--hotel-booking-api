package com.stayline.booking.exception;

import com.stayline.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class InvalidDateRangeException extends ApiException {

    public InvalidDateRangeException() {
        super(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "'to' must be after 'from'");
    }
}
