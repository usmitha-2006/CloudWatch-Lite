package com.cloudwatchlite.controller;

import com.cloudwatchlite.dto.AlertsResponse;
import com.cloudwatchlite.service.AlertService;
import com.cloudwatchlite.service.AlertStatusFilter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /** GET /api/alerts?status=active|resolved|all&amp;limit=20 */
    @GetMapping
    public AlertsResponse list(@RequestParam(name = "status", defaultValue = "all") String status,
                               @RequestParam(name = "limit", defaultValue = "20") int limit) {
        return alertService.list(AlertStatusFilter.parse(status), limit);
    }
}
