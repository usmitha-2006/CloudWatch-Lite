package com.cloudwatchlite.dto;

import java.time.Instant;
import java.util.List;

/** Returned by GET /api/metrics/history. Points are averaged into buckets of bucketSeconds. */
public record HistoryResponse(Instant from, Instant to, int minutes, long bucketSeconds, List<MetricPointDto> points) {
}
