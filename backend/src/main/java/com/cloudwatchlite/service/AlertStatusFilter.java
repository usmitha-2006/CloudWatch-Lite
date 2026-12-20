package com.cloudwatchlite.service;

import com.cloudwatchlite.exception.InvalidRequestException;

import java.util.Locale;

/** Which alerts GET /api/alerts should return. */
public enum AlertStatusFilter {
    ACTIVE,
    RESOLVED,
    ALL;

    public static AlertStatusFilter parse(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidRequestException("status must be one of: active, resolved, all");
        }
    }
}
