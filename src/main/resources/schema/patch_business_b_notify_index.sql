-- 给尚未包含业务 B 通知索引的已有库执行。
ALTER TABLE involve_conversion
    ADD INDEX idx_involve_conversion_pending_notify (sync_status, datetime_conversion, id);
