package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ClickMatchStatus;
import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.TiktokAdClick;
import biz.bidderdesk.postback.notify.service.TiktokConversionNotifyService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 判定 PB 与点击的匹配结果，并把点击字段写到转化记录上。
 */
@Component
public class TiktokClickMatchDecider {

    public void applyMatch(ConversionRecord conversionRecord,
                           ChannelPromotionLinkRecord promotionLinkRecord,
                           TiktokAdClick tiktokAdClick,
                           String clickId) {
        String channelUser = conversionRecord.getChannelUser();
        if (!StringUtils.hasText(channelUser)) {
            clearClickFields(conversionRecord);
            conversionRecord.setClickMatchStatus(ClickMatchStatus.missing_channel_user);
            return;
        }
        if (promotionLinkRecord != null
                && TiktokConversionNotifyService.PROMOTION_STATUS_ACTIVE
                .equalsIgnoreCase(promotionLinkRecord.getStatus())
                && !TiktokConversionNotifyService.TRAFFIC_TYPE_TIKTOK_ADS
                .equalsIgnoreCase(promotionLinkRecord.getTrafficType())) {
            clearClickFields(conversionRecord);
            conversionRecord.setClickMatchStatus(ClickMatchStatus.not_required);
            return;
        }

        boolean promotionReady = promotionLinkRecord != null
                && TiktokConversionNotifyService.PROMOTION_STATUS_ACTIVE
                .equalsIgnoreCase(promotionLinkRecord.getStatus());
        if (!StringUtils.hasText(clickId)) {
            clearClickFields(conversionRecord);
            conversionRecord.setClickMatchStatus(promotionReady
                    ? ClickMatchStatus.tiktok_ads_postback_without_click_id
                    : ClickMatchStatus.promotion_not_found);
            return;
        }

        conversionRecord.setClickId(clickId.trim());
        if (tiktokAdClick == null) {
            conversionRecord.setTiktokClickId(null);
            conversionRecord.setClientIpAddress(null);
            conversionRecord.setUserAgent(null);
            conversionRecord.setClickMatchStatus(ClickMatchStatus.tiktok_ads_click_id_without_click_record);
            return;
        }

        conversionRecord.setTiktokClickId(tiktokAdClick.getTiktokClickId());
        conversionRecord.setClientIpAddress(tiktokAdClick.getClientIpAddress());
        conversionRecord.setUserAgent(tiktokAdClick.getUserAgent());
        conversionRecord.setClickMatchStatus(ClickMatchStatus.matched);
    }

    private void clearClickFields(ConversionRecord conversionRecord) {
        conversionRecord.setClickId(null);
        conversionRecord.setTiktokClickId(null);
        conversionRecord.setClientIpAddress(null);
        conversionRecord.setUserAgent(null);
    }
}
