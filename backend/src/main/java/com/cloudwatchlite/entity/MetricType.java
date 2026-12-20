package com.cloudwatchlite.entity;

/** Resources that are monitored and can raise alerts. */
public enum MetricType {
    CPU("CPU"),
    MEMORY("Memory"),
    DISK("Disk");

    private final String label;

    MetricType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
