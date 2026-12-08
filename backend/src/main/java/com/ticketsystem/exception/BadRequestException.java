package com.ticketsystem.exception;

/**
 * Thrown when client input or state is invalid.
 * Results in HTTP 400 Bad Request.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
