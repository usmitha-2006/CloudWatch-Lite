package com.cloudwatchlite.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/** Typed view of the "cloudwatch.*" section of application.yml. */
@ConfigurationProperties(prefix = "cloudwatch")
public class MonitoringProperties {

    private String version = "dev";
    private final Sampling sampling = new Sampling();
    private final Retention retention = new Retention();
    private final Disk disk = new Disk();
    private final Defaults defaults = new Defaults();
    private final Cors cors = new Cors();

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public Sampling getSampling() { return sampling; }
    public Retention getRetention() { return retention; }
    public Disk getDisk() { return disk; }
    public Defaults getDefaults() { return defaults; }
    public Cors getCors() { return cors; }

    public static class Sampling {
        private long intervalMs = 3000;
        private long initialDelayMs = 2000;

        public long getIntervalMs() { return intervalMs; }
        public void setIntervalMs(long intervalMs) { this.intervalMs = intervalMs; }
        public long getInitialDelayMs() { return initialDelayMs; }
        public void setInitialDelayMs(long initialDelayMs) { this.initialDelayMs = initialDelayMs; }
    }

    public static class Retention {
        private int days = 7;
        private String cleanupCron = "0 15 3 * * *";

        public int getDays() { return days; }
        public void setDays(int days) { this.days = days; }
        public String getCleanupCron() { return cleanupCron; }
        public void setCleanupCron(String cleanupCron) { this.cleanupCron = cleanupCron; }
    }

    public static class Disk {
        /** Mount point to monitor. Blank means the system drive / root file system. */
        private String mount = "";

        public String getMount() { return mount; }
        public void setMount(String mount) { this.mount = mount; }
    }

    public static class Level {
        private double warning;
        private double critical;

        public Level() { }

        public Level(double warning, double critical) {
            this.warning = warning;
            this.critical = critical;
        }

        public double getWarning() { return warning; }
        public void setWarning(double warning) { this.warning = warning; }
        public double getCritical() { return critical; }
        public void setCritical(double critical) { this.critical = critical; }
    }

    public static class Defaults {
        private final Level cpu = new Level(70, 90);
        private final Level memory = new Level(75, 90);
        private final Level disk = new Level(80, 95);

        public Level getCpu() { return cpu; }
        public Level getMemory() { return memory; }
        public Level getDisk() { return disk; }
    }

    public static class Cors {
        private List<String> allowedOrigins = new ArrayList<>(List.of("http://localhost:5173"));

        public List<String> getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(List<String> allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }
}
