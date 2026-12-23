package com.cloudwatchlite.scheduler;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import com.cloudwatchlite.collector.MetricsCollector;
import com.cloudwatchlite.service.MetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Reads the host metrics at a fixed interval and hands them to the service for storage and alerting. */
@Component
@ConditionalOnProperty(
        name = "cloudwatch.sampling.local-collection-enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class MetricsCollectionScheduler {

    private static final Logger log = LoggerFactory.getLogger(MetricsCollectionScheduler.class);

    private final MetricsCollector collector;
    private final MetricsService metricsService;

    public MetricsCollectionScheduler(MetricsCollector collector, MetricsService metricsService) {
        this.collector = collector;
        this.metricsService = metricsService;
    }

    @Scheduled(fixedDelayString = "${cloudwatch.sampling.interval-ms:3000}",
            initialDelayString = "${cloudwatch.sampling.initial-delay-ms:2000}")
    public void collect() {
        try {
            metricsService.record(collector.collect());
        } catch (Exception e) {
            // Never let one failed cycle (for example a database outage) stop the schedule.
            log.error("Metric collection cycle failed: {}", e.toString());
        }
    }
}
