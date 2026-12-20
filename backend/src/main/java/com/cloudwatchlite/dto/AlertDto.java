package com.cloudwatchlite.dto;

import com.cloudwatchlite.entity.MetricType;
import com.cloudwatchlite.entity.Severity;

import java.time.Instant;

public record AlertDto(
        long id,
        MetricType metric,
        Severity severity,
        String status,
        String message,
        double metricValue,
        double thresholdValue,
        Instant triggeredAt,
        Instant resolvedAt) {
}
