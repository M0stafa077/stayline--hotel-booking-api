package com.stayline.auth.exception;

import com.stayline.api.exception.ApiException;
import org.springframework.http.HttpStatus;

public class EmailTakenException extends ApiException {

    public EmailTakenException() {
        super(HttpStatus.CONFLICT, "EMAIL_TAKEN", "Email is already registered");
    }
}
