-- 给尚未包含 Shein 冲正字段的已有库执行。
ALTER TABLE involve_conversion
    ADD COLUMN reversed_by_conversion_id VARCHAR(128) DEFAULT NULL AFTER sync_error,
    ADD COLUMN reversed_at DATETIME(3) DEFAULT NULL AFTER reversed_by_conversion_id,
    ADD INDEX idx_involve_conversion_order_item (order_id, advertiser_sub2);
