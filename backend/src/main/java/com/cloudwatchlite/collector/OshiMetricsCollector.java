package com.cloudwatchlite.collector;

import com.cloudwatchlite.config.MonitoringProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.io.File;
import java.net.InetAddress;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * Reads real host metrics with the OSHI library. Nothing in here is simulated.
 *
 * <p>CPU usage is the load between two consecutive calls to {@link #collect()}, so the very first
 * reading covers the time since this collector was created.
 */
@Component
public class OshiMetricsCollector implements MetricsCollector {

    private static final Logger log = LoggerFactory.getLogger(OshiMetricsCollector.class);

    private final CentralProcessor processor;
    private final GlobalMemory memory;
    private final OperatingSystem os;
    private final String configuredMount;
    private final SystemDetails details;
    private long[] previousTicks;

    public OshiMetricsCollector(MonitoringProperties properties) {
        SystemInfo systemInfo = new SystemInfo();
        this.processor = systemInfo.getHardware().getProcessor();
        this.memory = systemInfo.getHardware().getMemory();
        this.os = systemInfo.getOperatingSystem();
        this.configuredMount = properties.getDisk().getMount();
        this.previousTicks = processor.getSystemCpuLoadTicks();
        this.details = new SystemDetails(
                resolveHostname(),
                os.getFamily(),
                String.valueOf(os.getVersionInfo()),
                processor.getProcessorIdentifier().getName(),
                processor.getLogicalProcessorCount(),
                processor.getPhysicalProcessorCount());
    }

    @Override
    public synchronized MetricSnapshot collect() {
        double cpu = readCpuPercent();

        long memTotal = memory.getTotal();
        long memUsed = Math.max(0, memTotal - memory.getAvailable());

        DiskReading disk = readDisk();

        return new MetricSnapshot(Instant.now(), cpu, memUsed, memTotal,
                disk.used(), disk.total(), disk.mount(), os.getSystemUptime());
    }

    @Override
    public SystemDetails systemDetails() {
        return details;
    }

    private double readCpuPercent() {
        long[] currentTicks = processor.getSystemCpuLoadTicks();
        double load = processor.getSystemCpuLoadBetweenTicks(previousTicks, currentTicks) * 100.0;
        previousTicks = currentTicks;
        if (Double.isNaN(load) || Double.isInfinite(load)) {
            return 0;
        }
        return Math.min(100.0, Math.max(0.0, load));
    }

    private DiskReading readDisk() {
        String target = configuredMount == null || configuredMount.isBlank()
                ? defaultMount()
                : configuredMount.trim();

        List<OSFileStore> stores = os.getFileSystem().getFileStores(true);
        OSFileStore chosen = stores.stream()
                .filter(s -> sameMount(s.getMount(), target))
                .findFirst()
                .orElseGet(() -> stores.stream()
                        .filter(s -> s.getTotalSpace() > 0)
                        .max(Comparator.comparingLong(OSFileStore::getTotalSpace))
                        .orElse(null));

        if (chosen != null && chosen.getTotalSpace() > 0) {
            long total = chosen.getTotalSpace();
            long used = Math.max(0, total - chosen.getUsableSpace());
            return new DiskReading(chosen.getMount(), used, total);
        }

        // Last resort: ask the JVM about the target path.
        File file = new File(target);
        long total = file.getTotalSpace();
        long used = Math.max(0, total - file.getUsableSpace());
        if (total <= 0) {
            log.warn("Could not read disk usage for '{}'", target);
        }
        return new DiskReading(target, used, total);
    }

    private static String defaultMount() {
        String osName = System.getProperty("os.name", "").toLowerCase();
        if (osName.contains("win")) {
            String drive = System.getenv("SystemDrive");
            return (drive == null || drive.isBlank() ? "C:" : drive) + "\\";
        }
        return "/";
    }

    private static boolean sameMount(String a, String b) {
        return normalizeMount(a).equalsIgnoreCase(normalizeMount(b));
    }

    private static String normalizeMount(String mount) {
        if (mount == null) {
            return "";
        }
        String m = mount.trim().replace('\\', '/');
        while (m.length() > 1 && m.endsWith("/")) {
            m = m.substring(0, m.length() - 1);
        }
        // "C:\\" and "C:/" both become "C:"; the unix root "/" stays "/".
        return m;
    }

    private static String resolveHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            String fromEnv = System.getenv("COMPUTERNAME");
            if (fromEnv == null || fromEnv.isBlank()) {
                fromEnv = System.getenv("HOSTNAME");
            }
            return fromEnv == null || fromEnv.isBlank() ? "unknown-host" : fromEnv;
        }
    }

    private record DiskReading(String mount, long used, long total) {
    }
}
