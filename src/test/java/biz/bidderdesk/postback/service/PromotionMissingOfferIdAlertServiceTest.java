package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.PromotionMissingOfferIdAlert;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PromotionMissingOfferIdAlertServiceTest {

    @Test
    void listsPromotionsWithoutOfferId() {
        ChannelPromotionLinkRecordMapper mapper = mock(ChannelPromotionLinkRecordMapper.class);
        ChannelPromotionLinkRecord record = new ChannelPromotionLinkRecord();
        record.setChannelUser("sg_sheinbr1");
        record.setStatus("active");
        record.setTrafficType("tiktok_ads");
        when(mapper.findMissingOfferId()).thenReturn(Collections.singletonList(record));

        List<PromotionMissingOfferIdAlert> alerts =
                new PromotionMissingOfferIdAlertService(mapper).listAlerts();

        assertEquals(1, alerts.size());
        assertEquals("sg_sheinbr1", alerts.get(0).getChannelUser());
        assertTrue(alerts.get(0).getHint().contains("没有 offer_id"));
    }
}
