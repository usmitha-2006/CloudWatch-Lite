package com.cloudwatchlite.agent;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.io.File;
import java.net.InetAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public class LaptopAgent {

    private static final String API_URL =
            System.getenv().getOrDefault(
                    "CLOUDWATCH_API_URL",
                    "https://cloudwatch-lite-api.onrender.com");

    private static final String TOKEN =
            System.getenv("CLOUDWATCH_AGENT_TOKEN");

    private static final int INTERVAL_SECONDS = 5;

    private final CentralProcessor processor;
    private final GlobalMemory memory;
    private final OperatingSystem os;
    private final String hostname;
    private final String cpuModel;
    private final int logicalCores;
    private final int physicalCores;
    private long[] previousTicks;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public LaptopAgent() {
        SystemInfo info = new SystemInfo();

        processor = info.getHardware().getProcessor();
        memory = info.getHardware().getMemory();
        os = info.getOperatingSystem();

        hostname = resolveHostname();
        cpuModel = processor.getProcessorIdentifier().getName();
        logicalCores = processor.getLogicalProcessorCount();
        physicalCores = processor.getPhysicalProcessorCount();

        previousTicks = processor.getSystemCpuLoadTicks();
    }

    public static void main(String[] args) throws Exception {

        if (TOKEN == null || TOKEN.isBlank()) {
            System.err.println("ERROR: CLOUDWATCH_AGENT_TOKEN is not configured.");
            return;
        }

        LaptopAgent agent = new LaptopAgent();

        System.out.println("CloudWatch Lite Laptop Agent started.");
        System.out.println("Monitoring: " + agent.hostname);
        System.out.println("Backend: " + API_URL);

        while (true) {
            try {
                agent.collectAndSend();
            } catch (Exception e) {
                System.err.println("Collection/send failed: " + e.getMessage());
            }

            Thread.sleep(INTERVAL_SECONDS * 1000L);
        }
    }

    private void collectAndSend() throws Exception {

        double cpu = processor.getSystemCpuLoadBetweenTicks(previousTicks) * 100;
        previousTicks = processor.getSystemCpuLoadTicks();

        if (!Double.isFinite(cpu)) {
            cpu = 0;
        }

        cpu = Math.max(0, Math.min(100, cpu));

        long memoryTotal = memory.getTotal();
        long memoryUsed = Math.max(0, memoryTotal - memory.getAvailable());

        OSFileStore disk = os.getFileSystem().getFileStores(true)
                .stream()
                .filter(store -> store.getMount().equalsIgnoreCase(
                        System.getenv().getOrDefault("SystemDrive", "C:") + "\\"))
                .findFirst()
                .orElseGet(() -> os.getFileSystem().getFileStores(true)
                        .stream()
                        .filter(store -> store.getTotalSpace() > 0)
                        .max(Comparator.comparingLong(OSFileStore::getTotalSpace))
                        .orElse(null));

        if (disk == null || disk.getTotalSpace() <= 0) {
            throw new IllegalStateException("Unable to read disk information");
        }

        long diskTotal = disk.getTotalSpace();
        long diskUsed = Math.max(0, diskTotal - disk.getUsableSpace());

        String json = """
                {
                  "capturedAt": "%s",
                  "cpuPercent": %.2f,
                  "memoryUsedBytes": %d,
                  "memoryTotalBytes": %d,
                  "diskUsedBytes": %d,
                  "diskTotalBytes": %d,
                  "diskMount": "%s",
                  "uptimeSeconds": %d,
                  "hostname": "%s",
                  "osName": "%s",
                  "osVersion": "%s",
                  "cpuModel": "%s",
                  "logicalCores": %d,
                  "physicalCores": %d
                }
                """.formatted(
                Instant.now(),
                cpu,
                memoryUsed,
                memoryTotal,
                diskUsed,
                diskTotal,
                escape(disk.getMount()),
                os.getSystemUptime(),
                escape(hostname),
                escape(os.getFamily()),
                escape(String.valueOf(os.getVersionInfo())),
                escape(cpuModel),
                logicalCores,
                physicalCores
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/api/agent/metrics"))
                .header("Content-Type", "application/json")
                .header("X-Agent-Token", TOKEN)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            System.out.println("Metrics sent successfully: " + Instant.now());
        } else {
            System.err.println("Backend returned HTTP " + response.statusCode());
        }
    }

    private static String resolveHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return System.getenv().getOrDefault("COMPUTERNAME", "unknown-host");
        }
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}