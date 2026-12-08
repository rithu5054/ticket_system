package com.ticketsystem.exception;

/**
 * Thrown when an authenticated user attempts to access resources belonging to another user.
 * Results in HTTP 403 Forbidden.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
