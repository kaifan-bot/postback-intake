CREATE TABLE IF NOT EXISTS api_client (
    id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    access_key      VARCHAR(128) NOT NULL,
    channel         VARCHAR(64)  NOT NULL,
    status          VARCHAR(32)  NOT NULL,
    allowed_ips     VARCHAR(1024) DEFAULT NULL,
    created_at      DATETIME(3)  NOT NULL,
    last_used_at    DATETIME(3)  DEFAULT NULL,
    UNIQUE KEY uk_api_client_access_key (access_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS involve_conversion (
    id                           BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    api_client_id                BIGINT         NOT NULL,
    request_id                   VARCHAR(64)    NOT NULL,
    -- 我们自己生成的事件 ID，回传 TikTok 时作为 event_id
    event_id                     VARCHAR(36)    NOT NULL,
    conversion_id                VARCHAR(128)   NOT NULL,
    order_id                     VARCHAR(128)   DEFAULT NULL,
    offer_id                     VARCHAR(128)   DEFAULT NULL,
    offer_name                   VARCHAR(512)   DEFAULT NULL,
    datetime_conversion          DATETIME(3)    NOT NULL,
    datetime_conversion_updated  DATETIME(3)    DEFAULT NULL,
    -- Involve 原始状态文本（仅业务 A 入库写入）；不是 TikTok 同步结果
    status                       VARCHAR(64)    NOT NULL,
    usd_payout                   DECIMAL(18, 6) DEFAULT NULL,
    usd_sale_amount              DECIMAL(18, 6) DEFAULT NULL,
    payout_local                 DECIMAL(18, 6) DEFAULT NULL,
    sale_amount_local            DECIMAL(18, 6) DEFAULT NULL,
    conversion_currency          VARCHAR(8)     DEFAULT NULL,
    -- 推广主键。Involve 入库时从 aff_sub 写入。
    channel_user                 VARCHAR(128)   DEFAULT NULL,
    affiliate_sub1               VARCHAR(255)   DEFAULT NULL,
    affiliate_sub2               VARCHAR(255)   DEFAULT NULL,
    affiliate_sub3               VARCHAR(255)   DEFAULT NULL,
    affiliate_sub4               VARCHAR(255)   DEFAULT NULL,
    advertiser_sub1              VARCHAR(255)   DEFAULT NULL,
    advertiser_sub2              VARCHAR(255)   DEFAULT NULL,
    advertiser_sub3              VARCHAR(255)   DEFAULT NULL,
    advertiser_sub4              VARCHAR(255)   DEFAULT NULL,
    advertiser_sub5              VARCHAR(255)   DEFAULT NULL,
    -- PB 入库时匹配 tiktok_ad_click 后写入。不是 Involve 宏。
    click_id                     VARCHAR(64)    DEFAULT NULL,
    ttclid                       VARCHAR(1024)  DEFAULT NULL,
    client_ip                    VARCHAR(64)    DEFAULT NULL,
    user_agent                   VARCHAR(1024)  DEFAULT NULL,
    click_match_status           VARCHAR(64)    DEFAULT NULL,
    -- 业务 B 下游通知：入库写 pending/skipped；业务 B 写 synced/failed
    sync_status                  VARCHAR(32)    NOT NULL,
    -- 仅业务 B 写入：通知成功时间
    synced_at                    DATETIME(3)    DEFAULT NULL,
    -- 同步结果枚举：null=等待 pending；none=业务 B 通知成功；not_required=无需通知；failed=业务 B 通知失败
    sync_error                   VARCHAR(32)    DEFAULT NULL,
    -- 跳过发送的原因，例如 promotion_not_configured。pending/synced 时为空
    sync_skip_reason             VARCHAR(64)    DEFAULT NULL,
    -- 发送失败的原因，例如 missing_tiktok_access_token。仅 sync_status=failed 时有值
    sync_fail_reason             VARCHAR(64)    DEFAULT NULL,
    -- 发送失败的补充说明，例如 TikTok 返回码。仅 sync_status=failed 时有值
    sync_fail_detail             VARCHAR(512)   DEFAULT NULL,
    -- Shein 负数冲正：记下冲掉这条正数转化的负数 conversion_id
    reversed_by_conversion_id    VARCHAR(128)   DEFAULT NULL,
    reversed_at                  DATETIME(3)    DEFAULT NULL,
    created_at                   DATETIME(3)    NOT NULL,
    updated_at                   DATETIME(3)    NOT NULL,
    UNIQUE KEY uk_involve_conversion_event_id (event_id),
    UNIQUE KEY uk_involve_conversion_conversion_status (conversion_id, status),
    KEY idx_involve_conversion_conversion_id (conversion_id),
    KEY idx_involve_conversion_affiliate_sub1 (affiliate_sub1),
    KEY idx_involve_conversion_channel_user (channel_user),
    KEY idx_involve_conversion_sync_status_updated (sync_status, updated_at),
    KEY idx_involve_conversion_pending_notify (sync_status, datetime_conversion, id),
    KEY idx_involve_conversion_order_item (order_id, advertiser_sub2),
    KEY idx_involve_conversion_skip_reason (sync_status, sync_skip_reason, channel_user),
    KEY idx_involve_conversion_fail_reason (sync_status, sync_fail_reason)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS channel_promotion_link_record (
    id                            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    channel_user                  VARCHAR(128) NOT NULL,
    traffic_type                  VARCHAR(64)  NOT NULL,
    status                        VARCHAR(32)  NOT NULL,
    landing_url_template          VARCHAR(2048) DEFAULT NULL,
    affiliate_sub2_meaning        VARCHAR(64)  DEFAULT NULL,
    affiliate_sub3_meaning        VARCHAR(64)  DEFAULT NULL,
    affiliate_sub4_meaning        VARCHAR(64)  DEFAULT NULL,
    -- Involve offer_id。用来核对这条推广对应哪个 offer。
    offer_id                      VARCHAR(128) DEFAULT NULL,
    -- 最终广告主，人工选择：shopee / shein / tiktok_shop。发送时按这个组装字段。
    final_advertiser              VARCHAR(64)  DEFAULT NULL,
    tiktok_advertiser_id          VARCHAR(128) DEFAULT NULL,
    tiktok_event_source_id        VARCHAR(128) DEFAULT NULL,
    -- 这条推广自己的 TikTok Events API Access Token
    tiktok_access_token           VARCHAR(512) DEFAULT NULL,
    remark                        VARCHAR(512) DEFAULT NULL,
    created_at                    DATETIME(3)  NOT NULL,
    updated_at                    DATETIME(3)  NOT NULL,
    UNIQUE KEY uk_channel_promotion_link_channel_user (channel_user)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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
