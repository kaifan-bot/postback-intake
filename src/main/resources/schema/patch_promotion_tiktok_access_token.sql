-- 给已有推广表执行：token 改为按推广保存，不再走项目配置引用。
ALTER TABLE channel_promotion_link_record
    ADD COLUMN tiktok_access_token VARCHAR(512) DEFAULT NULL AFTER tiktok_event_source_id;

ALTER TABLE channel_promotion_link_record
    DROP COLUMN tiktok_access_token_reference;
