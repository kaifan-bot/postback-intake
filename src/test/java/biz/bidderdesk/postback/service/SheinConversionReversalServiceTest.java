package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncSkipReason;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SheinConversionReversalServiceTest {

    private InvolveConversionMapper mapper;
    private SheinConversionReversalService reversalService;

    @BeforeEach
    void setUp() {
        mapper = mock(InvolveConversionMapper.class);
        TiktokNotifyProperties properties = new TiktokNotifyProperties();
        properties.setSheinOfferNameKeyword("Shein");
        reversalService = new SheinConversionReversalService(mapper, new SheinOfferResolver(properties));
    }

    @Test
    void negativeSheinConversionReversesMatchingPositive() {
        InvolveConversion negative = sheinConversion(2L, "neg-1", "-3.57", "-0.38");
        InvolveConversion positive = sheinConversion(1L, "pos-1", "3.57", "0.38");
        positive.setSyncStatus(SyncStatus.pending);
        when(mapper.findPositiveByOrderAndItem("ORDER-1", "ITEM-1", "neg-1"))
                .thenReturn(Collections.singletonList(positive));

        Instant now = Instant.parse("2026-12-17T12:32:50Z");
        reversalService.applyAfterIngest(negative, now);

        verify(mapper).updateSyncOutcome(
                2L, SyncStatus.skipped, SyncErrorCode.not_required, SyncSkipReason.negative_amount,
                null, null, null, now);
        verify(mapper).markReversed(1L, "neg-1", now, now);
        assertEquals(SyncStatus.skipped, negative.getSyncStatus());
        assertEquals(SyncStatus.pending, positive.getSyncStatus());
    }

    @Test
    void positiveSheinConversionIsReversedWhenNegativeAlreadyExists() {
        InvolveConversion positive = sheinConversion(1L, "pos-1", "3.57", "0.38");
        positive.setSyncStatus(SyncStatus.pending);
        InvolveConversion negative = sheinConversion(2L, "neg-1", "-3.57", "-0.38");
        when(mapper.findNegativeByOrderAndItem("ORDER-1", "ITEM-1", "pos-1"))
                .thenReturn(Collections.singletonList(negative));

        Instant now = Instant.parse("2026-12-17T12:32:50Z");
        reversalService.applyAfterIngest(positive, now);

        verify(mapper).markReversed(1L, "neg-1", now, now);
        assertEquals("neg-1", positive.getReversedByConversionId());
        assertEquals(SyncStatus.pending, positive.getSyncStatus());
    }

    @Test
    void negativeWithoutItemIdDoesNotReverseOtherRows() {
        InvolveConversion negative = sheinConversion(2L, "neg-1", "-3.57", "-0.38");
        negative.setAdvertiserSub2(null);

        reversalService.applyAfterIngest(negative, Instant.parse("2026-12-17T12:32:50Z"));

        verify(mapper, never()).findPositiveByOrderAndItem(any(String.class), any(String.class), any(String.class));
        verify(mapper, never()).markReversed(any(Long.class), any(String.class), any(Instant.class), any(Instant.class));
    }

    @Test
    void negativeSheinConversionReversesAllMatchingStatusRows() {
        InvolveConversion negative = sheinConversion(3L, "neg-1", "-3.57", "-0.38");
        InvolveConversion pendingPositive = sheinConversion(1L, "pos-1", "3.57", "0.38");
        InvolveConversion approvedPositive = sheinConversion(2L, "pos-1", "3.57", "0.38");
        pendingPositive.setSyncStatus(SyncStatus.pending);
        approvedPositive.setSyncStatus(SyncStatus.pending);
        when(mapper.findPositiveByOrderAndItem("ORDER-1", "ITEM-1", "neg-1"))
                .thenReturn(java.util.Arrays.asList(pendingPositive, approvedPositive));

        Instant now = Instant.parse("2026-12-17T12:32:50Z");
        reversalService.applyAfterIngest(negative, now);

        verify(mapper).markReversed(1L, "neg-1", now, now);
        verify(mapper).markReversed(2L, "neg-1", now, now);
    }

    @Test
    void alreadySyncedPositiveKeepsSyncedWhenReversed() {
        InvolveConversion negative = sheinConversion(2L, "neg-1", "-3.57", "-0.38");
        InvolveConversion positive = sheinConversion(1L, "pos-1", "3.57", "0.38");
        positive.setSyncStatus(SyncStatus.synced);
        when(mapper.findPositiveByOrderAndItem("ORDER-1", "ITEM-1", "neg-1"))
                .thenReturn(Collections.singletonList(positive));

        Instant now = Instant.parse("2026-12-18T12:00:00Z");
        reversalService.applyAfterIngest(negative, now);

        verify(mapper).markReversed(eq(1L), eq("neg-1"), eq(now), eq(now));
        assertEquals(SyncStatus.synced, positive.getSyncStatus());
    }

    private InvolveConversion sheinConversion(Long id, String conversionId, String saleAmount, String payout) {
        InvolveConversion conversion = new InvolveConversion();
        conversion.setId(id);
        conversion.setConversionId(conversionId);
        conversion.setOfferName("Shein Global - CPS");
        conversion.setOrderId("ORDER-1");
        conversion.setAdvertiserSub2("ITEM-1");
        conversion.setUsdSaleAmount(new BigDecimal(saleAmount));
        conversion.setUsdPayout(new BigDecimal(payout));
        conversion.setSyncStatus(SyncStatus.pending);
        return conversion;
    }
}
