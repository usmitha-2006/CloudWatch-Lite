package com.cloudwatchlite.repository;

import com.cloudwatchlite.entity.AlertThreshold;
import com.cloudwatchlite.entity.MetricType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlertThresholdRepository extends JpaRepository<AlertThreshold, Long> {

    Optional<AlertThreshold> findByMetric(MetricType metric);
}
