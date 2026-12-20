package com.cloudwatchlite.collector;

/** Static facts about the monitored host. */
public record SystemDetails(
        String hostname,
        String osName,
        String osVersion,
        String cpuModel,
        int logicalCores,
        int physicalCores) {
}
