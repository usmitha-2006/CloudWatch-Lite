package com.cloudwatchlite.collector;

/** Source of host metrics. The production implementation reads real values through OSHI. */
public interface MetricsCollector {

    /** Reads the current CPU, memory, disk and uptime values. */
    MetricSnapshot collect();

    /** Static host information (hostname, OS, CPU model, core counts). */
    SystemDetails systemDetails();
}
