package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.notify.service.TiktokConversionNotifyService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TiktokAdClickAdmission {

    public static final int MAXIMUM_TIKTOK_CLICK_ID_LENGTH = 1000;
    public static final int MAXIMUM_CHANNEL_USER_LENGTH = 128;

    public TiktokAdClickRecordDecision decide(String channelUser,
                                              String tiktokClickId,
                                              ChannelPromotionLinkRecord promotionLinkRecord) {
        if (!StringUtils.hasText(tiktokClickId)) {
            return TiktokAdClickRecordDecision.MISSING_TIKTOK_CLICK_ID;
        }
        if (tiktokClickId.trim().length() > MAXIMUM_TIKTOK_CLICK_ID_LENGTH) {
            return TiktokAdClickRecordDecision.TIKTOK_CLICK_ID_TOO_LONG;
        }
        if (!StringUtils.hasText(channelUser)) {
            return TiktokAdClickRecordDecision.MISSING_CHANNEL_USER;
        }
        if (channelUser.trim().length() > MAXIMUM_CHANNEL_USER_LENGTH) {
            return TiktokAdClickRecordDecision.CHANNEL_USER_TOO_LONG;
        }
        if (promotionLinkRecord != null
                && TiktokConversionNotifyService.PROMOTION_STATUS_ACTIVE
                .equalsIgnoreCase(promotionLinkRecord.getStatus())
                && !TiktokConversionNotifyService.TRAFFIC_TYPE_TIKTOK_ADS
                .equalsIgnoreCase(promotionLinkRecord.getTrafficType())) {
            return TiktokAdClickRecordDecision.PROMOTION_NOT_TIKTOK_ADS;
        }
        return TiktokAdClickRecordDecision.RECORD;
    }
}
