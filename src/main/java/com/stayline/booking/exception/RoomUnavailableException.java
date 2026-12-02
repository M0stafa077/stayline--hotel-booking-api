package com.stayline.booking.exception;

import com.stayline.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class RoomUnavailableException extends ApiException {

    public RoomUnavailableException() {
        super(HttpStatus.CONFLICT, "ROOM_UNAVAILABLE", "Room is already booked for these dates");
    }
}
