package com.cloudwatchlite.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.cloudwatchlite.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;

class ThresholdValidatorTest {

    @Test
    void acceptsAWarningBelowTheCriticalLimit() {
        assertDoesNotThrow(() -> ThresholdValidator.validate(70, 90));
        assertDoesNotThrow(() -> ThresholdValidator.validate(0.5, 100));
    }

    @Test
    void rejectsWarningAtOrAboveCritical() {
        assertThrows(InvalidRequestException.class, () -> ThresholdValidator.validate(90, 90));
        assertThrows(InvalidRequestException.class, () -> ThresholdValidator.validate(95, 90));
    }

    @Test
    void rejectsValuesOutsideTheZeroToHundredRange() {
        assertThrows(InvalidRequestException.class, () -> ThresholdValidator.validate(0, 50));
        assertThrows(InvalidRequestException.class, () -> ThresholdValidator.validate(-5, 50));
        assertThrows(InvalidRequestException.class, () -> ThresholdValidator.validate(50, 100.5));
    }
}
