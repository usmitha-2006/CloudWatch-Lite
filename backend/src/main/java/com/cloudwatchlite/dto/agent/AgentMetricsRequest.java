
package com.cloudwatchlite.dto.agent;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record AgentMetricsRequest(

        @NotNull
        Instant capturedAt,

        @Min(0)
        @Max(100)
        double cpuPercent,

        @Min(0)
        long memoryUsedBytes,

        @Positive
        long memoryTotalBytes,

        @Min(0)
        long diskUsedBytes,

        @Positive
        long diskTotalBytes,

        @NotBlank
        String diskMount,

        @Min(0)
        long uptimeSeconds,

        @NotBlank
        String hostname,

        @NotBlank
        String osName,

        @NotBlank
        String osVersion,

        @NotBlank
        String cpuModel,

        @Min(1)
        int logicalCores,

        @Min(1)
        int physicalCores
) {
}
