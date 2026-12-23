package com.cloudwatchlite.controller;

import com.cloudwatchlite.collector.MetricSnapshot;
import com.cloudwatchlite.collector.SystemDetails;
import com.cloudwatchlite.dto.agent.AgentMetricsRequest;
import com.cloudwatchlite.service.MetricsService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/api/agent")
public class AgentMetricsController {

    private final MetricsService metricsService;
    private final String agentToken;

    public AgentMetricsController(
            MetricsService metricsService,
            @Value("${cloudwatch.agent.token:}") String agentToken) {
        this.metricsService = metricsService;
        this.agentToken = agentToken;
    }

    @PostMapping("/metrics")
    public void receiveMetrics(
            @RequestHeader(value = "X-Agent-Token", required = false) String token,
            @Valid @RequestBody AgentMetricsRequest request) {

        if (agentToken.isBlank() || token == null ||
                !MessageDigest.isEqual(
                        agentToken.getBytes(StandardCharsets.UTF_8),
                        token.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid agent token");
        }

        MetricSnapshot snapshot = new MetricSnapshot(
                request.capturedAt(),
                request.cpuPercent(),
                request.memoryUsedBytes(),
                request.memoryTotalBytes(),
                request.diskUsedBytes(),
                request.diskTotalBytes(),
                request.diskMount(),
                request.uptimeSeconds()
        );

        SystemDetails systemDetails = new SystemDetails(
                request.hostname(),
                request.osName(),
                request.osVersion(),
                request.cpuModel(),
                request.logicalCores(),
                request.physicalCores()
        );

        metricsService.recordAgent(snapshot, systemDetails);
    }
}