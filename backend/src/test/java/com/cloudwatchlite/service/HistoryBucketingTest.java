package com.cloudwatchlite.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HistoryBucketingTest {

    @Test
    void neverGoesBelowTheSamplingInterval() {
        assertEquals(3, HistoryBucketing.bucketSeconds(5, 300, 3));
        assertEquals(3, HistoryBucketing.bucketSeconds(15, 300, 3));
    }

    @Test
    void growsWithTheWindowSoThePointCountStaysBounded() {
        assertEquals(12, HistoryBucketing.bucketSeconds(60, 300, 3));
        assertEquals(288, HistoryBucketing.bucketSeconds(24 * 60, 300, 3));
        long week = HistoryBucketing.bucketSeconds(7 * 24 * 60, 300, 3);
        assertTrue(week * 300 >= 7 * 24 * 60 * 60L, "300 buckets must cover the whole window");
    }

    @Test
    void guardsAgainstAZeroInterval() {
        assertEquals(1, HistoryBucketing.bucketSeconds(1, 300, 0));
    }
}
