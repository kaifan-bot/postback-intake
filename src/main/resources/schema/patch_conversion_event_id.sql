-- 给仍按 conversion_id 唯一的已有库执行。
-- 每次 PB 改为独立一行：event_id 唯一，conversion_id + status 去重。
ALTER TABLE involve_conversion
    ADD COLUMN event_id VARCHAR(36) DEFAULT NULL AFTER request_id;

UPDATE involve_conversion
SET event_id = UUID()
WHERE event_id IS NULL OR event_id = '';

ALTER TABLE involve_conversion
    MODIFY COLUMN event_id VARCHAR(36) NOT NULL,
    DROP INDEX uk_involve_conversion_conversion_id,
    ADD UNIQUE KEY uk_involve_conversion_event_id (event_id),
    ADD UNIQUE KEY uk_involve_conversion_conversion_status (conversion_id, status),
    ADD INDEX idx_involve_conversion_conversion_id (conversion_id);
