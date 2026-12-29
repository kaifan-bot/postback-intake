package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.web.dto.AdminOption;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 运营页下拉选项。页面只展示这些值，不允许手填枚举。
 */
@Service
public class AdminOptionCatalogService {

    public Map<String, List<AdminOption>> listOptions() {
        Map<String, List<AdminOption>> options = new LinkedHashMap<String, List<AdminOption>>();
        options.put("apiClientChannels", Arrays.asList(
                new AdminOption("involve_postback", "Involve", "这个 key 只给 Involve 回传使用。创建后把生成的 PB 地址配到 Involve。")
        ));
        options.put("apiClientStatuses", Arrays.asList(
                new AdminOption("active", "启用", "启用后 Involve 才能用这个 key 把 PB 送进来。"),
                new AdminOption("disabled", "停用", "停用后新的 PB 进不来，已经入库的记录还在。")
        ));
        options.put("finalAdvertisers", Arrays.asList(
                new AdminOption("shopee", "Shopee", "Shopee 的 adv_sub2 是商品名，adv_sub3 是类目，adv_sub4 是新老客，adv_sub5 是店铺 ID。没有稳定商品 ID。"),
                new AdminOption("shein", "Shein", "Shein 的 adv_sub2 是商品 ID，adv_sub3 是商品名。发送时把商品 ID 放到 content_id。"),
                new AdminOption("tiktok_shop", "TikTok Shop", "TikTok Shop 的 adv_sub2 是规格 ID，adv_sub3 是商品名，adv_sub4 是商品 ID。发送时优先用规格 ID 作为 content_id。")
        ));
        options.put("trafficTypes", Arrays.asList(
                new AdminOption("tiktok_ads", "TikTok Ads", "必填。选了 TikTok Ads 后，这条推广的转化才会发给 TikTok，点击时也会记录 ttclid、IP、UA。")
        ));
        options.put("promotionStatuses", Arrays.asList(
                new AdminOption("active", "启用", "只有启用中的推广才会记点击、才会发给 TikTok。"),
                new AdminOption("disabled", "停用", "停用后新点击不再入库，后续转化也不会发给 TikTok。")
        ));
        options.put("affiliateSubMeanings", Arrays.asList(
                new AdminOption("unused", "不使用", "这个槽位不参与点击匹配。"),
                new AdminOption("click_id", "我们的点击 ID", "Involve 回传时，系统从这个槽位读取我们生成的 click_id，再去点击表匹配 ttclid。"),
                new AdminOption("ttclid", "TikTok 点击 ID", "Involve 回传时，系统从这个槽位直接读取 ttclid。"),
                new AdminOption("campaign_info", "广告计划信息", "这个槽位只记录广告计划信息，不用于点击匹配。"),
                new AdminOption("device_advertising_id", "设备广告 ID", "这个槽位记录 IDFA 和 GAID，不用于点击匹配。")
        ));
        options.put("conversionTimeZones", Arrays.asList(
                new AdminOption("UTC+8", "UTC+8", "按北京时间切天，转化时间也按 UTC+8 显示。"),
                new AdminOption("UTC+0", "UTC+0", "按 UTC 切天，转化时间也按 UTC+0 显示。")
        ));
        options.put("involveStatuses", Arrays.asList(
                new AdminOption("Pending", "Pending", "Involve 已记录下单，尚未最终确认。"),
                new AdminOption("Approved", "Approved", "Involve 已确认转化。"),
                new AdminOption("Paid", "Paid", "Involve 已付款。"),
                new AdminOption("Rejected", "Rejected", "Involve 拒绝了这笔转化，系统不会发给 TikTok。")
        ));
        options.put("syncStatuses", Arrays.asList(
                new AdminOption("pending", "待发送", "已经入库，等待发给 TikTok。"),
                new AdminOption("synced", "已发送", "已经成功发给 TikTok。"),
                new AdminOption("skipped", "已跳过", "这笔不需要发给 TikTok，具体原因看跳过原因。"),
                new AdminOption("failed", "发送失败", "应该发给 TikTok 但没有发出去，具体原因看失败原因。")
        ));
        options.put("clickMatchStatuses", Arrays.asList(
                new AdminOption("matched", "已匹配", "已经找到对应点击，ttclid、IP、UA 已写到这笔转化上。"),
                new AdminOption("not_required", "无需匹配", "这条推广不是 TikTok Ads，不需要匹配点击。"),
                new AdminOption("missing_channel_user", "缺少 channel_user", "PB 没有带回 aff_sub / channel_user。"),
                new AdminOption("promotion_not_found", "未配置推广", "这个 channel_user 还没有启用中的推广。"),
                new AdminOption("tiktok_ads_postback_without_click_id", "PB 未带回点击 ID", "这是 TikTok Ads 推广，但 PB 没有带回我们的 click_id。"),
                new AdminOption("tiktok_ads_click_id_without_click_record", "点击记录不存在", "PB 带回了 click_id，但点击表里没有对应记录。")
        ));
        options.put("syncSkipReasons", Arrays.asList(
                new AdminOption("status_not_eligible", "Involve 状态无需回传", "例如 Rejected，系统只记录不发送。"),
                new AdminOption("negative_amount", "负数金额", "负数转化只记录，不发给 TikTok。"),
                new AdminOption("shein_reversed", "Shein 已冲正", "历史记录曾因冲正跳过。现在冲正只记账，下单仍会发送。"),
                new AdminOption("missing_channel_user", "缺少 channel_user", "PB 没有带回 channel_user，无法判断是否属于 TikTok 推广，只入库不发送。"),
                new AdminOption("promotion_not_configured", "未配置推广", "这个 channel_user 还没有启用中的推广。配好后这些记录会重新进入待发送。"),
                new AdminOption("promotion_not_tiktok_ads", "推广不是 TikTok Ads", "推广已配置，但推广平台不是 TikTok Ads。"),
                new AdminOption("purchase_already_synced", "下单已回传", "同一 conversion_id 已经成功发给 TikTok，后续状态只记录不再重复发送下单。")
        ));
        options.put("syncFailReasons", Arrays.asList(
                new AdminOption("click_not_matched", "点击未匹配", "点击没有匹配上，详情里会显示具体卡在哪一步。"),
                new AdminOption("matched_click_missing_ttclid", "匹配点击缺少 ttclid", "已经找到点击记录，但记录里没有 ttclid。"),
                new AdminOption("missing_ttclid", "缺少 ttclid", "没有可用于回传 TikTok 的 ttclid。"),
                new AdminOption("missing_tiktok_event_source_id", "缺少 pixel", "推广没有配置 TikTok pixel。"),
                new AdminOption("missing_tiktok_access_token", "缺少 TikTok token", "推广没有配置这条推广自己的 TikTok token。"),
                new AdminOption("tiktok_api_failed", "TikTok 接口失败", "已经请求 TikTok，但接口返回失败。详情里会显示状态码和返回说明。"),
                new AdminOption("missing_payout_local", "缺少当地佣金", "发送 TikTok 只用当地佣金，没有 payout_local 就不发。"),
                new AdminOption("missing_conversion_currency", "缺少币种", "当地佣金没有对应币种，不能发给 TikTok。"),
                new AdminOption("missing_event_id", "缺少事件 ID", "没有我们自己的 event_id，不能发给 TikTok。"),
                new AdminOption("missing_final_advertiser", "推广链接缺少广告主", "推广链接还没有选择广告主，不能按对应策略组装发送字段。")
        ));
        return options;
    }
}
