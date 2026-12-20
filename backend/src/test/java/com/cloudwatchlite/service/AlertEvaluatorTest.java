package com.cloudwatchlite.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.cloudwatchlite.entity.Severity;
import com.cloudwatchlite.service.AlertEvaluator.Action;
import org.junit.jupiter.api.Test;

class AlertEvaluatorTest {

    @Test
    void classifiesUsageAgainstThresholds() {
        assertEquals(Severity.OK, AlertEvaluator.classify(10, 70, 90));
        assertEquals(Severity.OK, AlertEvaluator.classify(69.9, 70, 90));
        assertEquals(Severity.WARNING, AlertEvaluator.classify(70, 70, 90));
        assertEquals(Severity.WARNING, AlertEvaluator.classify(89.9, 70, 90));
        assertEquals(Severity.CRITICAL, AlertEvaluator.classify(90, 70, 90));
        assertEquals(Severity.CRITICAL, AlertEvaluator.classify(100, 70, 90));
    }

    @Test
    void opensAnAlertWhenAThresholdIsCrossedAndNoneIsOpen() {
        assertEquals(Action.OPEN, AlertEvaluator.decide(Severity.WARNING, null));
        assertEquals(Action.OPEN, AlertEvaluator.decide(Severity.CRITICAL, null));
    }

    @Test
    void doesNothingWhileUsageStaysNormalOrUnchanged() {
        assertEquals(Action.NONE, AlertEvaluator.decide(Severity.OK, null));
        assertEquals(Action.NONE, AlertEvaluator.decide(Severity.WARNING, Severity.WARNING));
        assertEquals(Action.NONE, AlertEvaluator.decide(Severity.CRITICAL, Severity.CRITICAL));
    }

    @Test
    void replacesTheOpenAlertWhenTheLevelChanges() {
        assertEquals(Action.REPLACE, AlertEvaluator.decide(Severity.CRITICAL, Severity.WARNING));
        assertEquals(Action.REPLACE, AlertEvaluator.decide(Severity.WARNING, Severity.CRITICAL));
    }

    @Test
    void resolvesTheOpenAlertWhenUsageIsNormalAgain() {
        assertEquals(Action.RESOLVE, AlertEvaluator.decide(Severity.OK, Severity.WARNING));
        assertEquals(Action.RESOLVE, AlertEvaluator.decide(Severity.OK, Severity.CRITICAL));
    }
}
