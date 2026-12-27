-- 给尚未包含跳过原因字段的已有库执行。
ALTER TABLE involve_conversion
    ADD COLUMN sync_skip_reason VARCHAR(64) DEFAULT NULL AFTER sync_error,
    ADD INDEX idx_involve_conversion_skip_reason (sync_status, sync_skip_reason, affiliate_sub1);
