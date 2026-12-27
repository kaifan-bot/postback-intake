package biz.bidderdesk.postback.domain;

/**
 * 转化被跳过、暂不发给 TikTok 的原因。
 * 存在 {@code involve_conversion.sync_skip_reason}。
 */
public enum SyncSkipReason {

    /** Involve 状态本身不需要回传。 */
    status_not_eligible,

    /** Shein 负数，或非 Shein 的负数金额。 */
    negative_amount,

    /** 历史跳过原因：Shein 正数曾因冲正未发送。新冲正只记账，不再用这个原因跳过。 */
    shein_reversed,

    /** PB 没有带回 channel_user，无法判断是否属于 TikTok 推广。 */
    missing_channel_user,

    /** 这个 channel_user 还没有启用中的推广配置。 */
    promotion_not_configured,

    /** 推广已配置，但不是 TikTok Ads。 */
    promotion_not_tiktok_ads,

    /** 同一 conversion_id 已经成功回传过下单事件。 */
    purchase_already_synced
}
