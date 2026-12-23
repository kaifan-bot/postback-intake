package biz.bidderdesk.postback.domain;

/**
 * PB 入库匹配 TikTok 广告点击时落到的位置。
 * 存在 {@code involve_conversion.click_match_status}。
 */
public enum ClickMatchStatus {

    /** 推广不是 TikTok ads，不需要匹配点击。 */
    not_required,

    /** 找到点击记录，已把 ttclid、IP、User-Agent 写到转化上。 */
    matched,

    /** PB 没有 affiliate_sub / channel_user。 */
    missing_channel_user,

    /** channel_user 对不上有效的推广记录。 */
    promotion_not_found,

    /** 是 TikTok ads 推广，但 PB 没有带回 click_id。 */
    tiktok_ads_postback_without_click_id,

    /** TikTok ads 推广带回了 click_id，但 tiktok_ad_click 里没有对应记录。 */
    tiktok_ads_click_id_without_click_record
}
