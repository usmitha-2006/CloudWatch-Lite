package com.cloudwatchlite.collector;

import java.time.Instant;

/** A single reading of the host's resources, as returned by a {@link MetricsCollector}. */
public record MetricSnapshot(
        Instant capturedAt,
        double cpuPercent,
        long memoryUsedBytes,
        long memoryTotalBytes,
        long diskUsedBytes,
        long diskTotalBytes,
        String diskMount,
        long uptimeSeconds) {

    public double memoryPercent() {
        return percent(memoryUsedBytes, memoryTotalBytes);
    }

    public double diskPercent() {
        return percent(diskUsedBytes, diskTotalBytes);
    }

    private static double percent(long used, long total) {
        if (total <= 0) {
            return 0;
        }
        return Math.min(100.0, Math.max(0.0, used * 100.0 / total));
    }
}
