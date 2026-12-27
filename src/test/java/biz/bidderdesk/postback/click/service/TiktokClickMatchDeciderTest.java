package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ClickMatchStatus;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.TiktokAdClick;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TiktokClickMatchDeciderTest {

    private final TiktokClickMatchDecider decider = new TiktokClickMatchDecider();

    @Test
    void marksMatchedAndCopiesClickFields() {
        InvolveConversion conversion = tiktokConversion();
        ChannelPromotionLinkRecord promotion = tiktokPromotion();
        TiktokAdClick click = new TiktokAdClick();
        click.setClickId("click-100");
        click.setTiktokClickId("ttclid-value");
        click.setClientIpAddress("203.0.113.10");
        click.setUserAgent("Mozilla/5.0");

        decider.applyMatch(conversion, promotion, click, "click-100");

        assertEquals(ClickMatchStatus.matched, conversion.getClickMatchStatus());
        assertEquals("click-100", conversion.getClickId());
        assertEquals("ttclid-value", conversion.getTiktokClickId());
        assertEquals("203.0.113.10", conversion.getClientIpAddress());
        assertEquals("Mozilla/5.0", conversion.getUserAgent());
    }

    @Test
    void marksPostbackWithoutClickId() {
        InvolveConversion conversion = tiktokConversion();
        decider.applyMatch(conversion, tiktokPromotion(), null, null);

        assertEquals(ClickMatchStatus.tiktok_ads_postback_without_click_id, conversion.getClickMatchStatus());
        assertNull(conversion.getClickId());
        assertNull(conversion.getTiktokClickId());
    }

    @Test
    void marksClickIdWithoutClickRecord() {
        InvolveConversion conversion = tiktokConversion();
        decider.applyMatch(conversion, tiktokPromotion(), null, "click-missing");

        assertEquals(ClickMatchStatus.tiktok_ads_click_id_without_click_record, conversion.getClickMatchStatus());
        assertEquals("click-missing", conversion.getClickId());
        assertNull(conversion.getTiktokClickId());
    }

    @Test
    void marksMissingChannelUser() {
        InvolveConversion conversion = new InvolveConversion();
        decider.applyMatch(conversion, tiktokPromotion(), null, null);
        assertEquals(ClickMatchStatus.missing_channel_user, conversion.getClickMatchStatus());
    }

    @Test
    void matchesStoredClickWhenPromotionIsNotConfiguredYet() {
        InvolveConversion conversion = tiktokConversion();
        TiktokAdClick click = new TiktokAdClick();
        click.setClickId("click-100");
        click.setTiktokClickId("ttclid-value");
        click.setClientIpAddress("203.0.113.10");
        click.setUserAgent("Mozilla/5.0");

        decider.applyMatch(conversion, null, click, "click-100");

        assertEquals(ClickMatchStatus.matched, conversion.getClickMatchStatus());
        assertEquals("click-100", conversion.getClickId());
        assertEquals("ttclid-value", conversion.getTiktokClickId());
    }

    @Test
    void marksPromotionNotFoundWhenClickCannotBeResolvedYet() {
        InvolveConversion conversion = tiktokConversion();
        decider.applyMatch(conversion, null, null, null);

        assertEquals(ClickMatchStatus.promotion_not_found, conversion.getClickMatchStatus());
        assertNull(conversion.getClickId());
    }

    @Test
    void marksNotRequiredForNonTiktokPromotion() {
        InvolveConversion conversion = tiktokConversion();
        ChannelPromotionLinkRecord promotion = tiktokPromotion();
        promotion.setTrafficType("openrtb");

        decider.applyMatch(conversion, promotion, null, "click-100");

        assertEquals(ClickMatchStatus.not_required, conversion.getClickMatchStatus());
        assertNull(conversion.getClickId());
    }

    private InvolveConversion tiktokConversion() {
        InvolveConversion conversion = new InvolveConversion();
        conversion.setPlatform("involve");
        conversion.setChannelUser("sg_sheinbr1");
        conversion.setAffiliateSub1("sg_sheinbr1");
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
