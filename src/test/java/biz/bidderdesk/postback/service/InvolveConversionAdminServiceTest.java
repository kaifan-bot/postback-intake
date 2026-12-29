package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ConversionUsdPayoutSummary;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import biz.bidderdesk.postback.web.dto.ConversionPageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InvolveConversionAdminServiceTest {

    private InvolveConversionMapper involveConversionMapper;
    private InvolveConversionAdminService involveConversionAdminService;

    @BeforeEach
    void setUp() {
        involveConversionMapper = mock(InvolveConversionMapper.class);
        involveConversionAdminService = new InvolveConversionAdminService(involveConversionMapper);
        when(involveConversionMapper.countConversions(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(0);
        when(involveConversionMapper.searchConversions(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());
        when(involveConversionMapper.sumUsdPayout(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(null);
    }

    @Test
    void utcPlusEightDateRangeUsesShanghaiDayBounds() {
        involveConversionAdminService.search(
                null, null, null, null, null, null, null, null, null, null,
                "2026-12-25", "2026-12-25", "UTC+8", 1, 20);

        ArgumentCaptor<Instant> startCaptor = ArgumentCaptor.forClass(Instant.class);
        ArgumentCaptor<Instant> endCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(involveConversionMapper).countConversions(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                startCaptor.capture(), endCaptor.capture());
        assertEquals(Instant.parse("2026-12-24T16:00:00Z"), startCaptor.getValue());
        assertEquals(Instant.parse("2026-12-25T15:59:59.999999999Z"), endCaptor.getValue());
    }

    @Test
    void utcPlusZeroDateRangeUsesUtcDayBounds() {
        involveConversionAdminService.search(
                null, null, null, null, null, null, null, null, null, null,
                "2026-12-25", "2026-12-25", "UTC+0", 1, 20);

        ArgumentCaptor<Instant> startCaptor = ArgumentCaptor.forClass(Instant.class);
        ArgumentCaptor<Instant> endCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(involveConversionMapper).countConversions(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                startCaptor.capture(), endCaptor.capture());
        assertEquals(Instant.parse("2026-12-25T00:00:00Z"), startCaptor.getValue());
        assertEquals(Instant.parse("2026-12-25T23:59:59.999999999Z"), endCaptor.getValue());
    }

    @Test
    void searchReturnsUsdPayoutTotalForCurrentFilter() {
        ConversionUsdPayoutSummary usdPayoutSummary = new ConversionUsdPayoutSummary();
        usdPayoutSummary.setUsdPayoutTotal(new BigDecimal("12.50"));
        usdPayoutSummary.setMissingUsdPayoutCount(3);
        when(involveConversionMapper.sumUsdPayout(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(usdPayoutSummary);

        ConversionPageResponse response = involveConversionAdminService.search(
                null, null, null, null, null, null, null, null, null, null,
                "2026-12-25", "2026-12-25", "UTC+8", 1, 20);

        assertEquals(new BigDecimal("12.50"), response.getUsdPayoutTotal());
        assertEquals(3, response.getMissingUsdPayoutCount());
    }

    @Test
    void unsupportedTimeZoneIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> involveConversionAdminService.search(
                null, null, null, null, null, null, null, null, null, null,
                "2026-12-25", "2026-12-25", "UTC+9", 1, 20));
    }

    @Test
    void searchPassesTrimmedOfferIdToMapper() {
        involveConversionAdminService.search(
                " 376 ", " 5880 ", " Shop ", " 520 ", " 17316 ",
                null, null, null, null, null,
                "2026-12-25", "2026-12-25", "UTC+8", 1, 20);

        verify(involveConversionMapper).countConversions(
                "376", "5880", "Shop", "520", "17316",
                null, null, null, null, null, Instant.parse("2026-12-24T16:00:00Z"),
                Instant.parse("2026-12-25T15:59:59.999999999Z"));
    }
}
