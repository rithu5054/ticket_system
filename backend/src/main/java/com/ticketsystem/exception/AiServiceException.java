package com.ticketsystem.exception;

/**
 * Thrown when an error occurs during AI model communication or response parsing.
 * Allows graceful degradation without crashing the core ticketing workflow.
 */
public class AiServiceException extends RuntimeException {

    public AiServiceException(String message) {
        super(message);
    }

    public AiServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
