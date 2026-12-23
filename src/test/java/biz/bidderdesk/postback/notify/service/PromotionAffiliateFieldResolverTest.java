package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.InvolveConversion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PromotionAffiliateFieldResolverTest {

    private final PromotionAffiliateFieldResolver resolver = new PromotionAffiliateFieldResolver();

    @Test
    void resolvesTiktokClickIdFromAffiliateSub3Meaning() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setAffiliateSub2("gaid-value");
        involveConversion.setAffiliateSub3("ttclid-value");
        involveConversion.setAffiliateSub4("campaign-value");

        ChannelPromotionLinkRecord promotionLinkRecord = new ChannelPromotionLinkRecord();
        promotionLinkRecord.setAffiliateSub2Meaning("gaid");
        promotionLinkRecord.setAffiliateSub3Meaning("ttclid");
        promotionLinkRecord.setAffiliateSub4Meaning("tt_campaign_id");

        assertEquals("ttclid-value", resolver.resolveTiktokClickId(involveConversion, promotionLinkRecord));
    }

    @Test
    void returnsNullWhenMeaningMissing() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setAffiliateSub3("ttclid-value");

        ChannelPromotionLinkRecord promotionLinkRecord = new ChannelPromotionLinkRecord();
        promotionLinkRecord.setAffiliateSub2Meaning("gaid");

        assertNull(resolver.resolveTiktokClickId(involveConversion, promotionLinkRecord));
    }
}
