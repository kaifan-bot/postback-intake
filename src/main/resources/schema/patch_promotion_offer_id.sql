-- 给已有推广表执行：补上 Involve offer_id，发送时按广告主区分映射。
ALTER TABLE channel_promotion_link_record
    ADD COLUMN offer_id VARCHAR(128) DEFAULT NULL AFTER affiliate_sub4_meaning;
