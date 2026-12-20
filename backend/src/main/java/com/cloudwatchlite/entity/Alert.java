package com.cloudwatchlite.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * An alert is active from the moment a threshold is crossed until usage drops back
 * below it (resolvedAt is null while active).
 */
@Entity
@Table(name = "alerts", indexes = {
        @Index(name = "idx_alerts_triggered_at", columnList = "triggered_at"),
        @Index(name = "idx_alerts_metric_resolved", columnList = "metric, resolved_at")
})
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MetricType metric;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Severity severity;

    @Column(nullable = false)
    private String message;

    @Column(name = "metric_value", nullable = false)
    private double metricValue;

    @Column(name = "threshold_value", nullable = false)
    private double thresholdValue;

    @Column(name = "triggered_at", nullable = false)
    private Instant triggeredAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    protected Alert() {
        // required by JPA
    }

    public Alert(MetricType metric, Severity severity, String message,
                 double metricValue, double thresholdValue, Instant triggeredAt) {
        this.metric = metric;
        this.severity = severity;
        this.message = message;
        this.metricValue = metricValue;
        this.thresholdValue = thresholdValue;
        this.triggeredAt = triggeredAt;
    }

    public void resolve(Instant when) {
        this.resolvedAt = when;
    }

    public boolean isActive() {
        return resolvedAt == null;
    }

    public Long getId() { return id; }
    public MetricType getMetric() { return metric; }
    public Severity getSeverity() { return severity; }
    public String getMessage() { return message; }
    public double getMetricValue() { return metricValue; }
    public double getThresholdValue() { return thresholdValue; }
    public Instant getTriggeredAt() { return triggeredAt; }
    public Instant getResolvedAt() { return resolvedAt; }
}
