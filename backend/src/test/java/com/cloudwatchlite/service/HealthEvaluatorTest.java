package com.cloudwatchlite.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cloudwatchlite.dto.HealthStatus;
import com.cloudwatchlite.dto.HealthSummary;
import com.cloudwatchlite.entity.MetricType;
import com.cloudwatchlite.entity.Severity;
import com.cloudwatchlite.service.HealthEvaluator.ResourceLevel;
import java.util.List;
import org.junit.jupiter.api.Test;

class HealthEvaluatorTest {

    @Test
    void isHealthyWhenEverythingIsOk() {
        HealthSummary summary = HealthEvaluator.evaluate(List.of(
                new ResourceLevel(MetricType.CPU, 12.0, Severity.OK, 70),
                new ResourceLevel(MetricType.MEMORY, 40.0, Severity.OK, 75),
                new ResourceLevel(MetricType.DISK, 55.0, Severity.OK, 80)));
        assertEquals(HealthStatus.HEALTHY, summary.status());
        assertTrue(summary.reasons().isEmpty());
    }

    @Test
    void takesTheWorstResourceAndExplainsWhy() {
        HealthSummary summary = HealthEvaluator.evaluate(List.of(
                new ResourceLevel(MetricType.CPU, 93.24, Severity.CRITICAL, 90),
                new ResourceLevel(MetricType.MEMORY, 78.0, Severity.WARNING, 75),
                new ResourceLevel(MetricType.DISK, 20.0, Severity.OK, 80)));
        assertEquals(HealthStatus.CRITICAL, summary.status());
        assertEquals(List.of(
                "CPU usage is 93.2% (critical limit 90%)",
                "Memory usage is 78.0% (warning limit 75%)"), summary.reasons());
    }

    @Test
    void warningIsEnoughForWarningStatus() {
        HealthSummary summary = HealthEvaluator.evaluate(List.of(
                new ResourceLevel(MetricType.DISK, 85.0, Severity.WARNING, 80)));
        assertEquals(HealthStatus.WARNING, summary.status());
        assertEquals(1, summary.reasons().size());
    }
}
