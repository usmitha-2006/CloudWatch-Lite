package com.cloudwatchlite.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

/** One persisted reading of the host's resource usage. */
@Entity
@Table(name = "metric_samples",
        indexes = @Index(name = "idx_metric_samples_captured_at", columnList = "captured_at"))
public class MetricSample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    @Column(name = "cpu_percent", nullable = false)
    private double cpuPercent;

    @Column(name = "memory_percent", nullable = false)
    private double memoryPercent;

    @Column(name = "memory_used_bytes", nullable = false)
    private long memoryUsedBytes;

    @Column(name = "memory_total_bytes", nullable = false)
    private long memoryTotalBytes;

    @Column(name = "disk_percent", nullable = false)
    private double diskPercent;

    @Column(name = "disk_used_bytes", nullable = false)
    private long diskUsedBytes;

    @Column(name = "disk_total_bytes", nullable = false)
    private long diskTotalBytes;

    @Column(name = "uptime_seconds", nullable = false)
    private long uptimeSeconds;

    protected MetricSample() {
        // required by JPA
    }

    public MetricSample(Instant capturedAt, double cpuPercent,
                        double memoryPercent, long memoryUsedBytes, long memoryTotalBytes,
                        double diskPercent, long diskUsedBytes, long diskTotalBytes,
                        long uptimeSeconds) {
        this.capturedAt = capturedAt;
        this.cpuPercent = cpuPercent;
        this.memoryPercent = memoryPercent;
        this.memoryUsedBytes = memoryUsedBytes;
        this.memoryTotalBytes = memoryTotalBytes;
        this.diskPercent = diskPercent;
        this.diskUsedBytes = diskUsedBytes;
        this.diskTotalBytes = diskTotalBytes;
        this.uptimeSeconds = uptimeSeconds;
    }

    public Long getId() { return id; }
    public Instant getCapturedAt() { return capturedAt; }
    public double getCpuPercent() { return cpuPercent; }
    public double getMemoryPercent() { return memoryPercent; }
    public long getMemoryUsedBytes() { return memoryUsedBytes; }
    public long getMemoryTotalBytes() { return memoryTotalBytes; }
    public double getDiskPercent() { return diskPercent; }
    public long getDiskUsedBytes() { return diskUsedBytes; }
    public long getDiskTotalBytes() { return diskTotalBytes; }
    public long getUptimeSeconds() { return uptimeSeconds; }
}
