package com.cloudwatchlite.service;

import com.cloudwatchlite.dto.HealthStatus;
import com.cloudwatchlite.dto.HealthSummary;
import com.cloudwatchlite.entity.MetricType;
import com.cloudwatchlite.entity.Severity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Pure rules that turn per-resource levels into one overall server health status. */
public final class HealthEvaluator {

    /** Level of one resource at one moment. */
    public record ResourceLevel(MetricType metric, double usagePercent, Severity severity, double limitPercent) {
    }

    private HealthEvaluator() {
    }

    /** The overall status is that of the worst resource. */
    public static HealthSummary evaluate(List<ResourceLevel> levels) {
        Severity worst = Severity.OK;
        List<String> reasons = new ArrayList<>();
        for (ResourceLevel level : levels) {
            if (level.severity().compareTo(worst) > 0) {
                worst = level.severity();
            }
            if (level.severity() != Severity.OK) {
                reasons.add(String.format(Locale.ROOT, "%s usage is %.1f%% (%s limit %.0f%%)",
                        level.metric().label(), level.usagePercent(),
                        level.severity().name().toLowerCase(Locale.ROOT), level.limitPercent()));
            }
        }
        HealthStatus status = switch (worst) {
            case OK -> HealthStatus.HEALTHY;
            case WARNING -> HealthStatus.WARNING;
            case CRITICAL -> HealthStatus.CRITICAL;
        };
        return new HealthSummary(status, List.copyOf(reasons));
    }
}
