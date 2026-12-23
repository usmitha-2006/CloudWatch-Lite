package com.cloudwatchlite.service;

import com.cloudwatchlite.collector.MetricSnapshot;
import com.cloudwatchlite.collector.MetricsCollector;
import com.cloudwatchlite.collector.SystemDetails;
import com.cloudwatchlite.config.MonitoringProperties;
import com.cloudwatchlite.dto.CurrentMetricsResponse;
import com.cloudwatchlite.dto.HealthSummary;
import com.cloudwatchlite.dto.HistoryResponse;
import com.cloudwatchlite.dto.MetricPointDto;
import com.cloudwatchlite.entity.AlertThreshold;
import com.cloudwatchlite.entity.MetricSample;
import com.cloudwatchlite.entity.MetricType;
import com.cloudwatchlite.entity.Severity;
import com.cloudwatchlite.exception.InvalidRequestException;
import com.cloudwatchlite.exception.MetricsUnavailableException;
import com.cloudwatchlite.repository.MetricSampleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/** Keeps the latest live reading in memory, stores history in MySQL and serves both to the API. */
@Service
public class MetricsService {

    static final int MAX_HISTORY_MINUTES = 7 * 24 * 60;
    static final int MAX_HISTORY_POINTS = 300;

    private final MetricSampleRepository sampleRepository;
    private final AlertService alertService;
    private final ThresholdService thresholdService;
    private final MetricsCollector collector;
    private final MonitoringProperties properties;
    private final AtomicReference<MetricSnapshot> latest = new AtomicReference<>();
    private final AtomicReference<SystemDetails> latestSystemDetails = new AtomicReference<>();

    public MetricsService(MetricSampleRepository sampleRepository, AlertService alertService,
                          ThresholdService thresholdService, MetricsCollector collector,
                          MonitoringProperties properties) {
        this.sampleRepository = sampleRepository;
        this.alertService = alertService;
        this.thresholdService = thresholdService;
        this.collector = collector;
        this.properties = properties;
    }

    /** Called by the scheduler for every new reading. The live value is cached before touching the database. */
   public void record(MetricSnapshot snapshot) {
    latestSystemDetails.set(collector.systemDetails());
    saveSnapshot(snapshot);
}

public void recordAgent(MetricSnapshot snapshot, SystemDetails systemDetails) {
    latestSystemDetails.set(systemDetails);
    saveSnapshot(snapshot);
}

private void saveSnapshot(MetricSnapshot snapshot) {
    latest.set(snapshot);
    sampleRepository.save(new MetricSample(
            snapshot.capturedAt(), round1(snapshot.cpuPercent()),
            round1(snapshot.memoryPercent()), snapshot.memoryUsedBytes(), snapshot.memoryTotalBytes(),
            round1(snapshot.diskPercent()), snapshot.diskUsedBytes(), snapshot.diskTotalBytes(),
            snapshot.uptimeSeconds()));
    alertService.evaluate(snapshot);
}

    public Optional<MetricSnapshot> latestSnapshot() {
        return Optional.ofNullable(latest.get());
    }

    public CurrentMetricsResponse getCurrent() {
        MetricSnapshot s = latest.get();
        if (s == null) {
            throw new MetricsUnavailableException("No metrics collected yet. Try again in a few seconds.");
        }
        Map<MetricType, AlertThreshold> thresholds = thresholdService.findAllByMetric();
     SystemDetails host = latestSystemDetails.get();
if (host == null) {
    host = collector.systemDetails();
}
        double cpu = s.cpuPercent();
        double mem = s.memoryPercent();
        double disk = s.diskPercent();
        AlertThreshold cpuT = thresholds.get(MetricType.CPU);
        AlertThreshold memT = thresholds.get(MetricType.MEMORY);
        AlertThreshold diskT = thresholds.get(MetricType.DISK);
        Severity cpuS = severity(cpu, cpuT);
        Severity memS = severity(mem, memT);
        Severity diskS = severity(disk, diskT);

        HealthSummary health = HealthEvaluator.evaluate(List.of(
                new HealthEvaluator.ResourceLevel(MetricType.CPU, cpu, cpuS, limit(cpuS, cpuT)),
                new HealthEvaluator.ResourceLevel(MetricType.MEMORY, mem, memS, limit(memS, memT)),
                new HealthEvaluator.ResourceLevel(MetricType.DISK, disk, diskS, limit(diskS, diskT))));

        return new CurrentMetricsResponse(
                s.capturedAt(),
                new CurrentMetricsResponse.Cpu(round1(cpu), host.logicalCores(), host.physicalCores(), host.cpuModel(),
                        cpuS, warning(cpuT), critical(cpuT)),
                new CurrentMetricsResponse.Memory(round1(mem), s.memoryUsedBytes(), s.memoryTotalBytes(),
                        memS, warning(memT), critical(memT)),
                new CurrentMetricsResponse.Disk(round1(disk), s.diskUsedBytes(), s.diskTotalBytes(), s.diskMount(),
                        diskS, warning(diskT), critical(diskT)),
                s.uptimeSeconds(),
                new CurrentMetricsResponse.SystemInfoDto(host.hostname(), host.osName(), host.osVersion()),
                health);
    }

    @Transactional(readOnly = true)
    public HistoryResponse getHistory(int minutes) {
        if (minutes < 1 || minutes > MAX_HISTORY_MINUTES) {
            throw new InvalidRequestException("minutes must be between 1 and " + MAX_HISTORY_MINUTES);
        }
        long intervalSeconds = Math.max(1, properties.getSampling().getIntervalMs() / 1000);
        long bucket = HistoryBucketing.bucketSeconds(minutes, MAX_HISTORY_POINTS, intervalSeconds);

        Instant to = Instant.now();
        // Align the window to bucket boundaries so a bucket keeps the same edges between refreshes.
        long fromEpoch = Math.floorDiv(to.getEpochSecond() - minutes * 60L, bucket) * bucket;
        Instant from = Instant.ofEpochSecond(fromEpoch);

        List<MetricPointDto> points = new ArrayList<>();
        for (MetricSampleRepository.BucketRow row : sampleRepository.findBuckets(from, bucket)) {
            Instant middle = from.plusSeconds(row.getBucketIndex().longValue() * bucket + bucket / 2);
            points.add(new MetricPointDto(middle, round1(row.getCpuPercent().doubleValue()),
                    round1(row.getMemoryPercent().doubleValue()), round1(row.getDiskPercent().doubleValue())));
        }
        return new HistoryResponse(from, to, minutes, bucket, points);
    }

    /** Deletes samples older than the retention period; returns how many rows were removed. */
    public int purgeOlderThan(Duration age) {
        return sampleRepository.deleteOlderThan(Instant.now().minus(age));
    }

    private static Severity severity(double value, AlertThreshold t) {
        if (t == null || !t.isEnabled()) {
            return Severity.OK;
        }
        return AlertEvaluator.classify(value, t.getWarningPercent(), t.getCriticalPercent());
    }

    private static double limit(Severity severity, AlertThreshold t) {
        if (t == null) {
            return 0;
        }
        return severity == Severity.CRITICAL ? t.getCriticalPercent() : t.getWarningPercent();
    }

    private static double warning(AlertThreshold t) {
        return t == null ? 0 : t.getWarningPercent();
    }

    private static double critical(AlertThreshold t) {
        return t == null ? 100 : t.getCriticalPercent();
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
