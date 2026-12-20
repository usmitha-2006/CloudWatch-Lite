package com.cloudwatchlite.dto;

import java.util.List;

/** Alerts plus the number that are currently active, so the UI can show a badge without a second call. */
public record AlertsResponse(long activeCount, List<AlertDto> alerts) {
}
