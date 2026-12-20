package com.cloudwatchlite.collector;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class MetricSnapshotTest {

    @Test
    void derivesPercentagesFromBytes() {
        MetricSnapshot s = new MetricSnapshot(Instant.now(), 10, 4_000, 16_000, 50, 200, "/", 99);
        assertEquals(25.0, s.memoryPercent(), 0.0001);
        assertEquals(25.0, s.diskPercent(), 0.0001);
    }

    @Test
    void handlesZeroTotals() {
        MetricSnapshot s = new MetricSnapshot(Instant.now(), 0, 0, 0, 0, 0, "/", 0);
        assertEquals(0.0, s.memoryPercent());
        assertEquals(0.0, s.diskPercent());
    }

    @Test
    void neverExceedsOneHundredPercent() {
        MetricSnapshot s = new MetricSnapshot(Instant.now(), 0, 200, 100, 500, 100, "/", 0);
        assertEquals(100.0, s.memoryPercent());
        assertEquals(100.0, s.diskPercent());
    }
}
