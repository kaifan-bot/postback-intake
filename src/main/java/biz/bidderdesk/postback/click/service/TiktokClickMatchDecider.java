package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ClickMatchStatus;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.TiktokAdClick;
import biz.bidderdesk.postback.notify.service.PromotionAffiliateFieldResolver;
import biz.bidderdesk.postback.notify.service.TiktokConversionNotifyService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 判定 PB 与点击的匹配结果，并把点击字段写到转化记录上。
 */
@Component
public class TiktokClickMatchDecider {

    private final PromotionAffiliateFieldResolver promotionAffiliateFieldResolver;

    public TiktokClickMatchDecider(PromotionAffiliateFieldResolver promotionAffiliateFieldResolver) {
        this.promotionAffiliateFieldResolver = promotionAffiliateFieldResolver;
    }

    public void applyMatch(InvolveConversion involveConversion,
                           ChannelPromotionLinkRecord promotionLinkRecord,
                           TiktokAdClick tiktokAdClick) {
        String channelUser = involveConversion.getAffiliateSub1();
        if (!StringUtils.hasText(channelUser)) {
            clearClickFields(involveConversion);
            involveConversion.setClickMatchStatus(ClickMatchStatus.missing_channel_user);
            return;
        }
        if (promotionLinkRecord == null
                || !TiktokConversionNotifyService.PROMOTION_STATUS_ACTIVE
                .equalsIgnoreCase(promotionLinkRecord.getStatus())) {
            clearClickFields(involveConversion);
            involveConversion.setClickMatchStatus(ClickMatchStatus.promotion_not_found);
            return;
        }
        if (!TiktokConversionNotifyService.TRAFFIC_TYPE_TIKTOK_ADS
                .equalsIgnoreCase(promotionLinkRecord.getTrafficType())) {
            clearClickFields(involveConversion);
            involveConversion.setClickMatchStatus(ClickMatchStatus.not_required);
            return;
        }

        String clickId = promotionAffiliateFieldResolver.resolveClickId(involveConversion, promotionLinkRecord);
        if (!StringUtils.hasText(clickId)) {
            clearClickFields(involveConversion);
            involveConversion.setClickMatchStatus(ClickMatchStatus.tiktok_ads_postback_without_click_id);
            return;
        }

        involveConversion.setClickId(clickId.trim());
        if (tiktokAdClick == null) {
            involveConversion.setTiktokClickId(null);
            involveConversion.setClientIpAddress(null);
            involveConversion.setUserAgent(null);
            involveConversion.setClickMatchStatus(ClickMatchStatus.tiktok_ads_click_id_without_click_record);
            return;
        }

        involveConversion.setTiktokClickId(tiktokAdClick.getTiktokClickId());
        involveConversion.setClientIpAddress(tiktokAdClick.getClientIpAddress());
        involveConversion.setUserAgent(tiktokAdClick.getUserAgent());
        involveConversion.setClickMatchStatus(ClickMatchStatus.matched);
    }

    private void clearClickFields(InvolveConversion involveConversion) {
        involveConversion.setClickId(null);
        involveConversion.setTiktokClickId(null);
        involveConversion.setClientIpAddress(null);
        involveConversion.setUserAgent(null);
    }
}
