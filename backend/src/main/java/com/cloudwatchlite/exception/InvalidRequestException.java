package com.cloudwatchlite.exception;

/** The client sent something that cannot be accepted (HTTP 400). */
public class InvalidRequestException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InvalidRequestException(String message) {
        super(message);
    }
}
