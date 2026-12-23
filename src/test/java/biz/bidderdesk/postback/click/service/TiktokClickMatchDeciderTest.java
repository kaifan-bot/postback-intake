package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ClickMatchStatus;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.TiktokAdClick;
import biz.bidderdesk.postback.notify.service.PromotionAffiliateFieldResolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TiktokClickMatchDeciderTest {

    private final TiktokClickMatchDecider decider =
            new TiktokClickMatchDecider(new PromotionAffiliateFieldResolver());

    @Test
    void marksMatchedAndCopiesClickFields() {
        InvolveConversion conversion = tiktokConversion("click-100");
        ChannelPromotionLinkRecord promotion = tiktokPromotion();
        TiktokAdClick click = new TiktokAdClick();
        click.setClickId("click-100");
        click.setTiktokClickId("ttclid-value");
        click.setClientIpAddress("203.0.113.10");
        click.setUserAgent("Mozilla/5.0");

        decider.applyMatch(conversion, promotion, click);

        assertEquals(ClickMatchStatus.matched, conversion.getClickMatchStatus());
        assertEquals("click-100", conversion.getClickId());
        assertEquals("ttclid-value", conversion.getTiktokClickId());
        assertEquals("203.0.113.10", conversion.getClientIpAddress());
        assertEquals("Mozilla/5.0", conversion.getUserAgent());
    }

    @Test
    void marksPostbackWithoutClickId() {
        InvolveConversion conversion = tiktokConversion(null);
        decider.applyMatch(conversion, tiktokPromotion(), null);

        assertEquals(ClickMatchStatus.tiktok_ads_postback_without_click_id, conversion.getClickMatchStatus());
        assertNull(conversion.getClickId());
        assertNull(conversion.getTiktokClickId());
    }

    @Test
    void marksClickIdWithoutClickRecord() {
        InvolveConversion conversion = tiktokConversion("click-missing");
        decider.applyMatch(conversion, tiktokPromotion(), null);

        assertEquals(ClickMatchStatus.tiktok_ads_click_id_without_click_record, conversion.getClickMatchStatus());
        assertEquals("click-missing", conversion.getClickId());
        assertNull(conversion.getTiktokClickId());
    }

    @Test
    void marksMissingChannelUser() {
        InvolveConversion conversion = new InvolveConversion();
        decider.applyMatch(conversion, tiktokPromotion(), null);
        assertEquals(ClickMatchStatus.missing_channel_user, conversion.getClickMatchStatus());
    }

    @Test
    void marksNotRequiredForNonTiktokPromotion() {
        InvolveConversion conversion = tiktokConversion("click-100");
        ChannelPromotionLinkRecord promotion = tiktokPromotion();
        promotion.setTrafficType("openrtb");

        decider.applyMatch(conversion, promotion, null);

        assertEquals(ClickMatchStatus.not_required, conversion.getClickMatchStatus());
        assertNull(conversion.getClickId());
    }

    private InvolveConversion tiktokConversion(String clickId) {
        InvolveConversion conversion = new InvolveConversion();
        conversion.setAffiliateSub1("sg_sheinbr1");
        conversion.setAffiliateSub3(clickId);
        return conversion;
    }

    private ChannelPromotionLinkRecord tiktokPromotion() {
        ChannelPromotionLinkRecord promotion = new ChannelPromotionLinkRecord();
        promotion.setChannelUser("sg_sheinbr1");
        promotion.setStatus("active");
        promotion.setTrafficType("tiktok_ads");
        promotion.setAffiliateSub3Meaning("click_id");
        return promotion;
    }
}
