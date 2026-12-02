package com.stayline.api.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String resource) {
        super(HttpStatus.NOT_FOUND, resource.toUpperCase() + "_NOT_FOUND", capitalize(resource) + " not found");
    }

    private static String capitalize(String value) {
        return value.substring(0, 1).toUpperCase() + value.substring(1).toLowerCase();
    }
}
