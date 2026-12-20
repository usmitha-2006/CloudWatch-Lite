package com.cloudwatchlite.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** Configurable warning/critical limits (in percent) for one resource. */
@Entity
@Table(name = "alert_thresholds")
public class AlertThreshold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 16)
    private MetricType metric;

    @Column(name = "warning_percent", nullable = false)
    private double warningPercent;

    @Column(name = "critical_percent", nullable = false)
    private double criticalPercent;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AlertThreshold() {
        // required by JPA
    }

    public AlertThreshold(MetricType metric, double warningPercent, double criticalPercent, boolean enabled) {
        this.metric = metric;
        this.warningPercent = warningPercent;
        this.criticalPercent = criticalPercent;
        this.enabled = enabled;
        this.updatedAt = Instant.now();
    }

    public void update(double warningPercent, double criticalPercent, boolean enabled) {
        this.warningPercent = warningPercent;
        this.criticalPercent = criticalPercent;
        this.enabled = enabled;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public MetricType getMetric() { return metric; }
    public double getWarningPercent() { return warningPercent; }
    public double getCriticalPercent() { return criticalPercent; }
    public boolean isEnabled() { return enabled; }
    public Instant getUpdatedAt() { return updatedAt; }
}
