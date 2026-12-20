-- CloudWatch Lite: one-time database + user setup (run as a MySQL admin, e.g. root).
-- 1. Replace 'change-me' with a password of your own.
-- 2. Put the same password in your .env file (DB_PASSWORD).
CREATE DATABASE IF NOT EXISTS cloudwatch_lite CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'cloudwatch'@'localhost' IDENTIFIED BY 'CloudWatch@2026';
GRANT ALL PRIVILEGES ON cloudwatch_lite.* TO 'cloudwatch'@'localhost';
FLUSH PRIVILEGES;
