-- 给已有推广表执行：补上最终广告主，发送时按这家广告主组装字段。
ALTER TABLE channel_promotion_link_record
    ADD COLUMN final_advertiser VARCHAR(64) DEFAULT NULL AFTER offer_id;
