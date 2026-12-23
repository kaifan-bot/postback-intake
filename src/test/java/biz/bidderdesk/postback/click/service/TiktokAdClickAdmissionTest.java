package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TiktokAdClickAdmissionTest {

    private final TiktokAdClickAdmission admission = new TiktokAdClickAdmission();

    @Test
    void recordsOnlyWhenTiktokClickIdAndMatchingPromotionArePresent() {
        assertEquals(TiktokAdClickRecordDecision.RECORD,
                admission.decide("sg_sheinbr1", "ttclid-value", tiktokPromotion(), "sg_sheinbr1"));
    }

    @Test
    void skipsWhenTiktokClickIdMissing() {
        assertEquals(TiktokAdClickRecordDecision.MISSING_TIKTOK_CLICK_ID,
                admission.decide("sg_sheinbr1", null, tiktokPromotion(), "sg_sheinbr1"));
    }

    @Test
    void skipsWhenLandingAffiliateSubDoesNotMatchChannelUser() {
        assertEquals(TiktokAdClickRecordDecision.LANDING_AFFILIATE_SUB_MISMATCH,
                admission.decide("sg_sheinbr1", "ttclid-value", tiktokPromotion(), "other-channel"));
    }

    private ChannelPromotionLinkRecord tiktokPromotion() {
        ChannelPromotionLinkRecord promotion = new ChannelPromotionLinkRecord();
        promotion.setStatus("active");
        promotion.setTrafficType("tiktok_ads");
        return promotion;
    }
}
