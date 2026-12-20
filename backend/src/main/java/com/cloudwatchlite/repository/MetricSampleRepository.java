package com.cloudwatchlite.repository;

import com.cloudwatchlite.entity.MetricSample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

public interface MetricSampleRepository extends JpaRepository<MetricSample, Long> {

    /** Averaged values of one time bucket. bucketIndex counts buckets from the "from" instant. */
    interface BucketRow {
        Number getBucketIndex();
        Number getCpuPercent();
        Number getMemoryPercent();
        Number getDiskPercent();
    }

    /** Groups all samples since "from" into buckets of bucketSeconds and averages them inside MySQL. */
    @Query(value = """
            SELECT TIMESTAMPDIFF(SECOND, :from, captured_at) DIV :bucketSeconds AS bucketIndex,
                   AVG(cpu_percent)    AS cpuPercent,
                   AVG(memory_percent) AS memoryPercent,
                   AVG(disk_percent)   AS diskPercent
            FROM metric_samples
            WHERE captured_at >= :from
            GROUP BY bucketIndex
            ORDER BY bucketIndex
            """, nativeQuery = true)
    List<BucketRow> findBuckets(@Param("from") Instant from, @Param("bucketSeconds") long bucketSeconds);

    @Modifying
    @Transactional
    @Query("delete from MetricSample m where m.capturedAt < :cutoff")
    int deleteOlderThan(@Param("cutoff") Instant cutoff);
}
