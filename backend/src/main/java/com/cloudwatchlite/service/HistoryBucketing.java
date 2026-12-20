package com.cloudwatchlite.service;

/** Chooses how wide the averaging buckets of a history query are so charts stay readable. */
public final class HistoryBucketing {

    private HistoryBucketing() {
    }

    /**
     * @param minutes           size of the requested window
     * @param maxPoints         upper bound of points the chart should receive
     * @param minBucketSeconds  never go below this (the sampling interval)
     */
    public static long bucketSeconds(int minutes, int maxPoints, long minBucketSeconds) {
        long windowSeconds = minutes * 60L;
        long needed = (windowSeconds + maxPoints - 1) / maxPoints;
        return Math.max(Math.max(1, minBucketSeconds), needed);
    }
}
