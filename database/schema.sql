-- Reference schema. The backend creates/updates these tables automatically on startup
-- (spring.jpa.hibernate.ddl-auto=update), so running this file is OPTIONAL.
USE cloudwatch_lite;

CREATE TABLE IF NOT EXISTS metric_samples (
  id                 BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  captured_at        DATETIME(6)  NOT NULL,
  cpu_percent        DOUBLE       NOT NULL,
  memory_percent     DOUBLE       NOT NULL,
  memory_used_bytes  BIGINT       NOT NULL,
  memory_total_bytes BIGINT       NOT NULL,
  disk_percent       DOUBLE       NOT NULL,
  disk_used_bytes    BIGINT       NOT NULL,
  disk_total_bytes   BIGINT       NOT NULL,
  uptime_seconds     BIGINT       NOT NULL,
  INDEX idx_metric_samples_captured_at (captured_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS alert_thresholds (
  id               BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  metric           VARCHAR(16)  NOT NULL,
  warning_percent  DOUBLE       NOT NULL,
  critical_percent DOUBLE       NOT NULL,
  enabled          BIT          NOT NULL,
  updated_at       DATETIME(6)  NOT NULL,
  UNIQUE KEY uk_alert_thresholds_metric (metric)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS alerts (
  id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  metric          VARCHAR(16)  NOT NULL,
  severity        VARCHAR(16)  NOT NULL,
  message         VARCHAR(255) NOT NULL,
  metric_value    DOUBLE       NOT NULL,
  threshold_value DOUBLE       NOT NULL,
  triggered_at    DATETIME(6)  NOT NULL,
  resolved_at     DATETIME(6)  NULL,
  INDEX idx_alerts_triggered_at (triggered_at),
  INDEX idx_alerts_metric_resolved (metric, resolved_at)
) ENGINE=InnoDB;
