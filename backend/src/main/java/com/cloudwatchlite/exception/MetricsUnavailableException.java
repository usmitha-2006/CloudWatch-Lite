package com.cloudwatchlite.exception;

/** No metrics have been collected yet, e.g. right after startup (HTTP 503). */
public class MetricsUnavailableException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public MetricsUnavailableException(String message) {
        super(message);
    }
}
