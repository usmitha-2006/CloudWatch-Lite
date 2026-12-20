package com.cloudwatchlite.dto;

import java.util.List;

/** Overall server health plus a plain-language reason for every resource that is not OK. */
public record HealthSummary(HealthStatus status, List<String> reasons) {
}
