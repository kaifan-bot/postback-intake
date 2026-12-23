-- 给尚未包含 TikTok 点击表和 PB 匹配字段的已有库执行。
ALTER TABLE involve_conversion
    ADD COLUMN click_id VARCHAR(64) DEFAULT NULL AFTER offer_status,
    ADD COLUMN ttclid VARCHAR(1024) DEFAULT NULL AFTER click_id,
    ADD COLUMN client_ip VARCHAR(64) DEFAULT NULL AFTER ttclid,
    ADD COLUMN user_agent VARCHAR(1024) DEFAULT NULL AFTER client_ip,
    ADD COLUMN click_match_status VARCHAR(64) DEFAULT NULL AFTER user_agent;

CREATE TABLE IF NOT EXISTS tiktok_ad_click (
    id            BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY,
    click_id      VARCHAR(64)   NOT NULL,
    channel_user  VARCHAR(128)  NOT NULL,
    ttclid        VARCHAR(1024) NOT NULL,
    client_ip     VARCHAR(64)   DEFAULT NULL,
    user_agent    VARCHAR(1024) DEFAULT NULL,
    clicked_at    DATETIME(3)   NOT NULL,
    created_at    DATETIME(3)   NOT NULL,
    UNIQUE KEY uk_tiktok_ad_click_click_id (click_id),
    KEY idx_tiktok_ad_click_clicked_at (clicked_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
