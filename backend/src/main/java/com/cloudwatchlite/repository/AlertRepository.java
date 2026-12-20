package com.cloudwatchlite.repository;

import com.cloudwatchlite.entity.Alert;
import com.cloudwatchlite.entity.MetricType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByMetricAndResolvedAtIsNull(MetricType metric);

    long countByResolvedAtIsNull();

    List<Alert> findAllByOrderByTriggeredAtDesc(Pageable pageable);

    List<Alert> findByResolvedAtIsNullOrderByTriggeredAtDesc(Pageable pageable);

    List<Alert> findByResolvedAtIsNotNullOrderByTriggeredAtDesc(Pageable pageable);
}
