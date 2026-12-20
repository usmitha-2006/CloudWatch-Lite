package com.cloudwatchlite.dto;

import com.cloudwatchlite.entity.MetricType;

import java.time.Instant;

public record ThresholdDto(MetricType metric, double warningPercent, double criticalPercent,
                           boolean enabled, Instant updatedAt) {
}
