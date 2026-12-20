package com.cloudwatchlite.dto;

import java.time.Instant;

/** One (possibly averaged) point of the usage history. */
public record MetricPointDto(Instant timestamp, double cpuPercent, double memoryPercent, double diskPercent) {
}
