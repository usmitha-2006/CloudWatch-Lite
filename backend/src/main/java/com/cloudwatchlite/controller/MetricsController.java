package com.cloudwatchlite.controller;

import com.cloudwatchlite.dto.CurrentMetricsResponse;
import com.cloudwatchlite.dto.HistoryResponse;
import com.cloudwatchlite.service.MetricsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/current")
    public CurrentMetricsResponse current() {
        return metricsService.getCurrent();
    }

    @GetMapping("/history")
    public HistoryResponse history(@RequestParam(name = "minutes", defaultValue = "60") int minutes) {
        return metricsService.getHistory(minutes);
    }
}
