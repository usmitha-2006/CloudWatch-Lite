package com.cloudwatchlite.dto;

import java.time.Instant;

/** Returned by GET /api/health: is the API itself (and its database and collector) working? */
public record HealthResponse(
        String status,
        String service,
        String version,
        Instant time,
        String database,
        String collector,
        Instant lastSampleAt) {
}
