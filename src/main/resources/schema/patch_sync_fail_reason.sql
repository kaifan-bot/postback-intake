-- 给尚未包含失败原因字段的已有库执行。
ALTER TABLE involve_conversion
    ADD COLUMN sync_fail_reason VARCHAR(64) DEFAULT NULL AFTER sync_skip_reason,
    ADD COLUMN sync_fail_detail VARCHAR(512) DEFAULT NULL AFTER sync_fail_reason,
    ADD INDEX idx_involve_conversion_fail_reason (sync_status, sync_fail_reason);
