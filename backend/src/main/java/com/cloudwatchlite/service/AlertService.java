package com.cloudwatchlite.service;

import com.cloudwatchlite.collector.MetricSnapshot;
import com.cloudwatchlite.dto.AlertDto;
import com.cloudwatchlite.dto.AlertsResponse;
import com.cloudwatchlite.entity.Alert;
import com.cloudwatchlite.entity.AlertThreshold;
import com.cloudwatchlite.entity.MetricType;
import com.cloudwatchlite.entity.Severity;
import com.cloudwatchlite.exception.InvalidRequestException;
import com.cloudwatchlite.repository.AlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Opens and resolves alerts as resource usage crosses the configured thresholds. */
@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);
    private static final int MAX_LIMIT = 200;

    private final AlertRepository alertRepository;
    private final ThresholdService thresholdService;

    public AlertService(AlertRepository alertRepository, ThresholdService thresholdService) {
        this.alertRepository = alertRepository;
        this.thresholdService = thresholdService;
    }

    @Transactional
    public void evaluate(MetricSnapshot snapshot) {
        Map<MetricType, AlertThreshold> thresholds = thresholdService.findAllByMetric();
        for (MetricType type : MetricType.values()) {
            AlertThreshold threshold = thresholds.get(type);
            double value = valueOf(snapshot, type);
            Severity current = threshold == null || !threshold.isEnabled()
                    ? Severity.OK
                    : AlertEvaluator.classify(value, threshold.getWarningPercent(), threshold.getCriticalPercent());

            List<Alert> open = alertRepository.findByMetricAndResolvedAtIsNull(type);
            Severity openSeverity = open.isEmpty() ? null : open.get(0).getSeverity();
            Instant now = snapshot.capturedAt();

            switch (AlertEvaluator.decide(current, openSeverity)) {
                case NONE -> { }
                case OPEN -> openAlert(type, current, value, threshold, now);
                case REPLACE -> {
                    resolveAll(open, now);
                    openAlert(type, current, value, threshold, now);
                }
                case RESOLVE -> resolveAll(open, now);
            }
        }
    }

    @Transactional(readOnly = true)
    public AlertsResponse list(AlertStatusFilter filter, int limit) {
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new InvalidRequestException("limit must be between 1 and " + MAX_LIMIT);
        }
        Pageable page = PageRequest.of(0, limit);
        List<Alert> alerts = switch (filter) {
            case ACTIVE -> alertRepository.findByResolvedAtIsNullOrderByTriggeredAtDesc(page);
            case RESOLVED -> alertRepository.findByResolvedAtIsNotNullOrderByTriggeredAtDesc(page);
            case ALL -> alertRepository.findAllByOrderByTriggeredAtDesc(page);
        };
        return new AlertsResponse(alertRepository.countByResolvedAtIsNull(),
                alerts.stream().map(AlertService::toDto).toList());
    }

    private void openAlert(MetricType type, Severity severity, double value, AlertThreshold threshold, Instant now) {
        double limit = severity == Severity.CRITICAL ? threshold.getCriticalPercent() : threshold.getWarningPercent();
        String message = String.format(Locale.ROOT, "%s usage is %.1f%% (%s threshold %.0f%%)",
                type.label(), value, severity.name().toLowerCase(Locale.ROOT), limit);
        alertRepository.save(new Alert(type, severity, message, round1(value), limit, now));
        log.info("Alert opened: {}", message);
    }

    private void resolveAll(List<Alert> open, Instant now) {
        for (Alert alert : open) {
            alert.resolve(now);
            alertRepository.save(alert);
            log.info("Alert resolved: {} {}", alert.getMetric(), alert.getSeverity());
        }
    }

    private static double valueOf(MetricSnapshot snapshot, MetricType type) {
        return switch (type) {
            case CPU -> snapshot.cpuPercent();
            case MEMORY -> snapshot.memoryPercent();
            case DISK -> snapshot.diskPercent();
        };
    }

    private static AlertDto toDto(Alert a) {
        return new AlertDto(a.getId(), a.getMetric(), a.getSeverity(), a.isActive() ? "ACTIVE" : "RESOLVED",
                a.getMessage(), a.getMetricValue(), a.getThresholdValue(), a.getTriggeredAt(), a.getResolvedAt());
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
