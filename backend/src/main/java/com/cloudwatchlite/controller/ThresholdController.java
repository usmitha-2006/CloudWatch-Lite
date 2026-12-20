package com.cloudwatchlite.controller;

import com.cloudwatchlite.dto.ThresholdDto;
import com.cloudwatchlite.dto.ThresholdUpdateRequest;
import com.cloudwatchlite.entity.MetricType;
import com.cloudwatchlite.service.ThresholdService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/thresholds")
public class ThresholdController {

    private final ThresholdService thresholdService;

    public ThresholdController(ThresholdService thresholdService) {
        this.thresholdService = thresholdService;
    }

    @GetMapping
    public List<ThresholdDto> list() {
        return thresholdService.list();
    }

    /** PUT /api/thresholds/CPU, /MEMORY or /DISK */
    @PutMapping("/{metric}")
    public ThresholdDto update(@PathVariable("metric") MetricType metric,
                               @Valid @RequestBody ThresholdUpdateRequest request) {
        return thresholdService.update(metric, request);
    }
}
