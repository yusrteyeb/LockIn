package com.lockin.api.common;

/** Wrong credentials or invalid token → HTTP 401. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
