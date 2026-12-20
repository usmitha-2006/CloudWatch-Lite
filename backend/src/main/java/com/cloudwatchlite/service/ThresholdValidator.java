package com.cloudwatchlite.service;

import com.cloudwatchlite.exception.InvalidRequestException;

/** Business rules for threshold values (field-level range checks live on the request DTO). */
public final class ThresholdValidator {

    private ThresholdValidator() {
    }

    public static void validate(double warningPercent, double criticalPercent) {
        if (warningPercent <= 0 || criticalPercent > 100) {
            throw new InvalidRequestException("Thresholds must be between 0 (exclusive) and 100 percent");
        }
        if (warningPercent >= criticalPercent) {
            throw new InvalidRequestException("The warning threshold must be lower than the critical threshold");
        }
    }
}
