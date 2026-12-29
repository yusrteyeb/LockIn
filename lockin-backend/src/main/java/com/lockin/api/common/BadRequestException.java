package com.lockin.api.common;

/** Business rule violated by the request → HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
