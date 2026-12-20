package com.cloudwatchlite.service;

import com.cloudwatchlite.entity.Severity;

/** Pure alert rules (no database, no Spring) so they are easy to test. */
public final class AlertEvaluator {

    /** What to do with the alert records of one resource after a new reading. */
    public enum Action {
        /** Nothing changes. */
        NONE,
        /** Usage crossed a threshold: open a new alert. */
        OPEN,
        /** Usage moved to a different level: close the open alert and open one for the new level. */
        REPLACE,
        /** Usage is back to normal: close the open alert. */
        RESOLVE
    }

    private AlertEvaluator() {
    }

    /** CRITICAL at or above the critical limit, WARNING at or above the warning limit, otherwise OK. */
    public static Severity classify(double usagePercent, double warningPercent, double criticalPercent) {
        if (usagePercent >= criticalPercent) {
            return Severity.CRITICAL;
        }
        if (usagePercent >= warningPercent) {
            return Severity.WARNING;
        }
        return Severity.OK;
    }

    /**
     * @param current      level of the latest reading
     * @param openSeverity severity of the currently open alert, or null if there is none
     */
    public static Action decide(Severity current, Severity openSeverity) {
        if (openSeverity == null) {
            return current == Severity.OK ? Action.NONE : Action.OPEN;
        }
        if (current == Severity.OK) {
            return Action.RESOLVE;
        }
        return current == openSeverity ? Action.NONE : Action.REPLACE;
    }
}
