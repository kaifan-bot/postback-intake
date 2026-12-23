package biz.bidderdesk.postback.click.service;

/**
 * TikTok 跳转请求是否应写入 {@code tiktok_ad_click}。
 */
public enum TiktokAdClickRecordDecision {

    RECORD,
    MISSING_TIKTOK_CLICK_ID,
    TIKTOK_CLICK_ID_TOO_LONG,
    MISSING_CHANNEL_USER,
    CHANNEL_USER_TOO_LONG,
    PROMOTION_NOT_FOUND,
    PROMOTION_NOT_TIKTOK_ADS,
    LANDING_AFFILIATE_SUB_MISMATCH
}
