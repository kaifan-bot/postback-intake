package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.InvolveConversion;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 按推广链接记录上配置的含义，解析 Involve 的 affiliate_sub* 值。
 */
@Component
public class PromotionAffiliateFieldResolver {

    public static final String MEANING_TIKTOK_CLICK_ID = "ttclid";
    public static final String MEANING_CLICK_ID = "click_id";

    public String resolveByMeaning(InvolveConversion involveConversion,
                                   ChannelPromotionLinkRecord promotionLinkRecord,
                                   String meaning) {
        if (!StringUtils.hasText(meaning) || involveConversion == null || promotionLinkRecord == null) {
            return null;
        }
        String normalizedMeaning = meaning.trim();
        if (normalizedMeaning.equalsIgnoreCase(safe(promotionLinkRecord.getAffiliateSub2Meaning()))) {
            return involveConversion.getAffiliateSub2();
        }
        if (normalizedMeaning.equalsIgnoreCase(safe(promotionLinkRecord.getAffiliateSub3Meaning()))) {
            return involveConversion.getAffiliateSub3();
        }
        if (normalizedMeaning.equalsIgnoreCase(safe(promotionLinkRecord.getAffiliateSub4Meaning()))) {
            return involveConversion.getAffiliateSub4();
        }
        return null;
    }

    public String resolveTiktokClickId(InvolveConversion involveConversion,
                                       ChannelPromotionLinkRecord promotionLinkRecord) {
        return resolveByMeaning(involveConversion, promotionLinkRecord, MEANING_TIKTOK_CLICK_ID);
    }

    public String resolveClickId(InvolveConversion involveConversion,
                                 ChannelPromotionLinkRecord promotionLinkRecord) {
        return resolveByMeaning(involveConversion, promotionLinkRecord, MEANING_CLICK_ID);
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
