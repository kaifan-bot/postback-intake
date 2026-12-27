package biz.bidderdesk.postback.domain;

/**
 * 转化应该发给 TikTok 但没有发出去的原因。
 * 存在 {@code involve_conversion.sync_fail_reason}。
 */
public enum SyncFailReason {

    /** 点击没有匹配上。具体卡在哪一步看 {@code click_match_status}。 */
    click_not_matched,

    /** 已匹配点击，但点击记录里没有 ttclid。 */
    matched_click_missing_ttclid,

    /** 没有可用的 ttclid。 */
    missing_ttclid,

    /** 推广缺少 TikTok pixel。 */
    missing_tiktok_event_source_id,

    /** 推广缺少 TikTok Events API token。 */
    missing_tiktok_access_token,

    /** TikTok Events API 返回失败。 */
    tiktok_api_failed,

    /** 没有当地佣金，发送时不再改用美元。 */
    missing_payout_local,

    /** 当地佣金没有对应币种，不能发出去。 */
    missing_conversion_currency,

    /** 没有我们自己的事件 ID，不能发给 TikTok。 */
    missing_event_id,

    /** 推广链接没有选择广告主，不能按对应策略组装发送字段。 */
    missing_final_advertiser
}
