package com.cloudwatchlite.controller;

import com.cloudwatchlite.dto.HealthResponse;
import com.cloudwatchlite.service.AppHealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final AppHealthService healthService;

    public HealthController(AppHealthService healthService) {
        this.healthService = healthService;
    }

    /** 200 when the service works, 503 when the database is down. */
    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        HealthResponse response = healthService.check();
        int status = "DOWN".equals(response.status()) ? 503 : 200;
        return ResponseEntity.status(status).body(response);
    }
}
