package com.cloudwatchlite.collector;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cloudwatchlite.config.MonitoringProperties;
import org.junit.jupiter.api.Test;

/** Runs against the real machine: no mocks, no fake numbers. */
class OshiMetricsCollectorTest {

    @Test
    void readsRealHostMetrics() throws InterruptedException {
        OshiMetricsCollector collector = new OshiMetricsCollector(new MonitoringProperties());

        Thread.sleep(1200); // CPU usage is measured between two readings
        MetricSnapshot s = collector.collect();

        assertNotNull(s.capturedAt());
        assertTrue(s.cpuPercent() >= 0 && s.cpuPercent() <= 100, "cpu=" + s.cpuPercent());
        assertTrue(s.memoryTotalBytes() > 0, "total memory must be known");
        assertTrue(s.memoryUsedBytes() > 0 && s.memoryUsedBytes() <= s.memoryTotalBytes());
        assertTrue(s.diskTotalBytes() > 0, "disk total must be known");
        assertTrue(s.diskUsedBytes() >= 0 && s.diskUsedBytes() <= s.diskTotalBytes());
        assertFalse(s.diskMount().isBlank());
        assertTrue(s.uptimeSeconds() > 0, "uptime must be positive");
    }

    @Test
    void consecutiveReadingsStayInRange() throws InterruptedException {
        OshiMetricsCollector collector = new OshiMetricsCollector(new MonitoringProperties());
        for (int i = 0; i < 3; i++) {
            Thread.sleep(1000);
            double cpu = collector.collect().cpuPercent();
            assertTrue(cpu >= 0 && cpu <= 100, "cpu=" + cpu);
        }
    }

    @Test
    void describesTheHost() {
        SystemDetails d = new OshiMetricsCollector(new MonitoringProperties()).systemDetails();
        assertFalse(d.hostname().isBlank());
        assertFalse(d.osName().isBlank());
        assertTrue(d.logicalCores() >= 1);
        assertTrue(d.physicalCores() >= 1);
    }
}
