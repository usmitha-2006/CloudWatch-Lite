package com.cloudwatchlite.dto;

import java.time.Instant;
import java.util.List;

/** Error body returned for every failed API call. */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details) {
}
