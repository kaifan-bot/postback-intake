package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.config.AdminApiProperties;
import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import biz.bidderdesk.postback.service.ConversionRecordStore;
import biz.bidderdesk.postback.service.ConversionRecordStoreRegistry;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import biz.bidderdesk.postback.web.dto.ChannelPromotionSaveResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChannelPromotionLinkServiceTest {

    private ChannelPromotionLinkRecordMapper promotionMapper;
    private ConversionRecordStore conversionRecordStore;
    private ChannelPromotionLinkService promotionLinkService;

    @BeforeEach
    void setUp() {
        promotionMapper = mock(ChannelPromotionLinkRecordMapper.class);
        conversionRecordStore = mock(ConversionRecordStore.class);
        when(conversionRecordStore.platform()).thenReturn("involve");
        TiktokNotifyProperties properties = new TiktokNotifyProperties();
        properties.setLookbackDays(7);
        promotionLinkService = new ChannelPromotionLinkService(
                promotionMapper,
                new ConversionRecordStoreRegistry(java.util.Collections.singletonList(conversionRecordStore)),
                properties,
                new AdminApiProperties());
    }

    @Test
    void savingActiveTiktokPromotionRequeuesSkippedPostbacks() {
        ChannelPromotionLinkRecord promotion = activeTiktokPromotion();
        when(promotionMapper.findByChannelUser("sg_sheinbr1")).thenReturn(null);
        when(conversionRecordStore.countPromotionNotConfigured(eq("sg_sheinbr1"), any(Instant.class)))
                .thenReturn(3, 0);
        when(conversionRecordStore.requeuePromotionNotConfigured(eq("sg_sheinbr1"), any(Instant.class), any(Instant.class)))
                .thenReturn(3);

        ChannelPromotionSaveResponse response = promotionLinkService.save(promotion);

        verify(promotionMapper).insert(promotion);
        assertEquals("device_advertising_id", promotion.getAffiliateSub4Meaning());
        verify(conversionRecordStore).requeuePromotionNotConfigured(eq("sg_sheinbr1"), any(Instant.class), any(Instant.class));
        assertEquals(3, response.getRequeuedConversionCount());
        assertEquals(0, response.getWaitingConversionCount());
        assertTrue(response.getHint().contains("已将 3 条"));
        assertTrue(response.getTiktokLandingUrl().startsWith(
                "https://track.bidderdesk.com/click/tiktok?channel_user=sg_sheinbr1&redirect="));
    }

    @Test
    void savingInactivePromotionDoesNotRequeue() {
        ChannelPromotionLinkRecord promotion = activeTiktokPromotion();
        promotion.setStatus("disabled");
        when(promotionMapper.findByChannelUser("sg_sheinbr1")).thenReturn(null);
        when(conversionRecordStore.countPromotionNotConfigured(eq("sg_sheinbr1"), any(Instant.class))).thenReturn(2);

        ChannelPromotionSaveResponse response = promotionLinkService.save(promotion);

        verify(conversionRecordStore, never()).requeuePromotionNotConfigured(
                any(String.class), any(Instant.class), any(Instant.class));
        assertEquals(0, response.getRequeuedConversionCount());
        assertEquals(2, response.getWaitingConversionCount());
        assertTrue(response.getHint().contains("仍有 2 条"));
    }

    private ChannelPromotionLinkRecord activeTiktokPromotion() {
        ChannelPromotionLinkRecord promotion = new ChannelPromotionLinkRecord();
        promotion.setChannelUser("sg_sheinbr1");
        promotion.setOfferId("4949");
        promotion.setFinalAdvertiser("shein");
        promotion.setTrafficType("tiktok_ads");
        promotion.setStatus("active");
        promotion.setLandingUrlTemplate("https://s.shopee.ph/example?aff_sub=sg_sheinbr1");
        promotion.setAffiliateSub2Meaning("campaign_info");
        promotion.setAffiliateSub3Meaning("click_id");
        promotion.setAffiliateSub4Meaning("device_advertising_id");
        promotion.setTiktokEventSourceId("PIXELCODE");
        promotion.setTiktokAccessToken("token-value");
        return promotion;
    }
}
