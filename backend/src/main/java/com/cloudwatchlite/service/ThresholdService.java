package com.cloudwatchlite.service;

import com.cloudwatchlite.config.MonitoringProperties;
import com.cloudwatchlite.dto.ThresholdDto;
import com.cloudwatchlite.dto.ThresholdUpdateRequest;
import com.cloudwatchlite.entity.AlertThreshold;
import com.cloudwatchlite.entity.MetricType;
import com.cloudwatchlite.exception.InvalidRequestException;
import com.cloudwatchlite.repository.AlertThresholdRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Reads and edits the alert thresholds. Defaults from application.yml are stored on first use. */
@Service
public class ThresholdService {

    private final AlertThresholdRepository repository;
    private final MonitoringProperties properties;
    private volatile boolean seeded;

    public ThresholdService(AlertThresholdRepository repository, MonitoringProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public Map<MetricType, AlertThreshold> findAllByMetric() {
        ensureDefaults();
        Map<MetricType, AlertThreshold> result = new EnumMap<>(MetricType.class);
        for (AlertThreshold threshold : repository.findAll()) {
            result.put(threshold.getMetric(), threshold);
        }
        return result;
    }

    @Transactional
    public List<ThresholdDto> list() {
        return findAllByMetric().values().stream().map(ThresholdService::toDto).toList();
    }

    @Transactional
    public ThresholdDto update(MetricType metric, ThresholdUpdateRequest request) {
        ensureDefaults();
        ThresholdValidator.validate(request.warningPercent(), request.criticalPercent());
        AlertThreshold threshold = repository.findByMetric(metric)
                .orElseThrow(() -> new InvalidRequestException("No threshold configured for " + metric));
        boolean enabled = request.enabled() != null ? request.enabled() : threshold.isEnabled();
        threshold.update(request.warningPercent(), request.criticalPercent(), enabled);
        return toDto(repository.save(threshold));
    }

    private synchronized void ensureDefaults() {
        if (seeded) {
            return;
        }
        MonitoringProperties.Defaults defaults = properties.getDefaults();
        seedIfMissing(MetricType.CPU, defaults.getCpu());
        seedIfMissing(MetricType.MEMORY, defaults.getMemory());
        seedIfMissing(MetricType.DISK, defaults.getDisk());
        seeded = true;
    }

    private void seedIfMissing(MetricType metric, MonitoringProperties.Level level) {
        if (repository.findByMetric(metric).isEmpty()) {
            ThresholdValidator.validate(level.getWarning(), level.getCritical());
            repository.save(new AlertThreshold(metric, level.getWarning(), level.getCritical(), true));
        }
    }

    static ThresholdDto toDto(AlertThreshold t) {
        return new ThresholdDto(t.getMetric(), t.getWarningPercent(), t.getCriticalPercent(),
                t.isEnabled(), t.getUpdatedAt());
    }
}
