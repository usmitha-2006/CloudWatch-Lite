package com.cloudwatchlite.scheduler;

import com.cloudwatchlite.config.MonitoringProperties;
import com.cloudwatchlite.service.MetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/** Deletes history older than cloudwatch.retention.days so the database does not grow forever. */
@Component
public class RetentionScheduler {

    private static final Logger log = LoggerFactory.getLogger(RetentionScheduler.class);

    private final MetricsService metricsService;
    private final MonitoringProperties properties;

    public RetentionScheduler(MetricsService metricsService, MonitoringProperties properties) {
        this.metricsService = metricsService;
        this.properties = properties;
    }

    @Scheduled(cron = "${cloudwatch.retention.cleanup-cron:0 15 3 * * *}")
    public void purge() {
        try {
            int days = Math.max(1, properties.getRetention().getDays());
            int deleted = metricsService.purgeOlderThan(Duration.ofDays(days));
            log.info("Retention cleanup removed {} samples older than {} days", deleted, days);
        } catch (Exception e) {
            log.error("Retention cleanup failed: {}", e.toString());
        }
    }
}
