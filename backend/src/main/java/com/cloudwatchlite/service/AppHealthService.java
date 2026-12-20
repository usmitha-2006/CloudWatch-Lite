package com.cloudwatchlite.service;

import com.cloudwatchlite.collector.MetricSnapshot;
import com.cloudwatchlite.config.MonitoringProperties;
import com.cloudwatchlite.dto.HealthResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Health of CloudWatch Lite itself (not the monitored server): API, database and collector. */
@Service
public class AppHealthService {

    private static final String SERVICE_NAME = "cloudwatch-lite";

    private final JdbcTemplate jdbcTemplate;
    private final MetricsService metricsService;
    private final MonitoringProperties properties;

    public AppHealthService(JdbcTemplate jdbcTemplate, MetricsService metricsService, MonitoringProperties properties) {
        this.jdbcTemplate = jdbcTemplate;
        this.metricsService = metricsService;
        this.properties = properties;
    }

    public HealthResponse check() {
        String database = databaseStatus();
        MetricSnapshot latest = metricsService.latestSnapshot().orElse(null);
        String collector = collectorStatus(latest);

        String status;
        if ("DOWN".equals(database)) {
            status = "DOWN";
        } else if ("STALE".equals(collector)) {
            status = "DEGRADED";
        } else {
            status = "UP";
        }
        return new HealthResponse(status, SERVICE_NAME, properties.getVersion(), Instant.now(),
                database, collector, latest == null ? null : latest.capturedAt());
    }

    private String databaseStatus() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return "UP";
        } catch (Exception e) {
            return "DOWN";
        }
    }

    private String collectorStatus(MetricSnapshot latest) {
        if (latest == null) {
            return "STARTING";
        }
        long maxAgeMs = Math.max(15_000, properties.getSampling().getIntervalMs() * 5);
        boolean fresh = Duration.between(latest.capturedAt(), Instant.now()).toMillis() <= maxAgeMs;
        return fresh ? "UP" : "STALE";
    }
}
