package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.PromotionNotConfiguredAlert;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PromotionNotConfiguredAlertServiceTest {

    @Test
    void fillsHintForUnconfiguredChannelUser() {
        ConversionRecordStore conversionRecordStore = mock(ConversionRecordStore.class);
        when(conversionRecordStore.platform()).thenReturn("involve");
        TiktokNotifyProperties properties = new TiktokNotifyProperties();
        properties.setLookbackDays(7);
        PromotionNotConfiguredAlert alert = new PromotionNotConfiguredAlert();
        alert.setChannelUser("sg_sheinbr1");
        alert.setSkippedConversionCount(4);
        when(conversionRecordStore.findPromotionNotConfiguredAlerts(any(Instant.class)))
                .thenReturn(Collections.singletonList(alert));

        List<PromotionNotConfiguredAlert> alerts =
                new PromotionNotConfiguredAlertService(
                        new ConversionRecordStoreRegistry(Collections.singletonList(conversionRecordStore)),
                        properties).listRecentAlerts();

        assertEquals(1, alerts.size());
        assertTrue(alerts.get(0).getHint().contains("sg_sheinbr1"));
        assertTrue(alerts.get(0).getHint().contains("4 条 PB"));
    }
}
