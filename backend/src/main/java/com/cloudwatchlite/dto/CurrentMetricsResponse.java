package com.cloudwatchlite.dto;

import com.cloudwatchlite.entity.Severity;

import java.time.Instant;

/** Latest reading, enriched with thresholds and overall health. Returned by GET /api/metrics/current. */
public record CurrentMetricsResponse(
        Instant capturedAt,
        Cpu cpu,
        Memory memory,
        Disk disk,
        long uptimeSeconds,
        SystemInfoDto system,
        HealthSummary health) {

    public record Cpu(double usagePercent, int logicalCores, int physicalCores, String model,
                      Severity status, double warningThreshold, double criticalThreshold) {
    }

    public record Memory(double usagePercent, long usedBytes, long totalBytes,
                         Severity status, double warningThreshold, double criticalThreshold) {
    }

    public record Disk(double usagePercent, long usedBytes, long totalBytes, String mount,
                       Severity status, double warningThreshold, double criticalThreshold) {
    }

    public record SystemInfoDto(String hostname, String osName, String osVersion) {
    }
}
