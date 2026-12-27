package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.click.service.TiktokClickMatchService;
import biz.bidderdesk.postback.config.PostbackIntakeProperties;
import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ClickMatchStatus;
import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncFailReason;
import biz.bidderdesk.postback.domain.SyncSkipReason;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import biz.bidderdesk.postback.service.ConversionRecordStore;
import biz.bidderdesk.postback.service.ConversionRecordStoreRegistry;
import biz.bidderdesk.postback.notify.support.TiktokEventsApiClient;
import biz.bidderdesk.postback.notify.support.TiktokEventsApiResult;
import biz.bidderdesk.postback.notify.support.TiktokPurchaseEventProperties;
import biz.bidderdesk.postback.notify.support.TiktokRequestRateLimiter;
import biz.bidderdesk.postback.notify.support.TiktokSyncFailDetailAssembler;
import biz.bidderdesk.postback.service.InvolveConversionStatusResolver;
import biz.bidderdesk.postback.service.SheinOfferResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TiktokConversionNotifyServiceTest {

    private ConversionRecordStore conversionRecordStore;
    private ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper;
    private TiktokEventsApiClient tiktokEventsApiClient;
    private TiktokClickMatchService tiktokClickMatchService;
    private TiktokPurchasePropertiesAssembler purchasePropertiesAssembler;
    private TiktokConversionNotifyService notifyService;

    @BeforeEach
    void setUp() throws Exception {
        TiktokNotifyProperties notifyProperties = new TiktokNotifyProperties();
        conversionRecordStore = mock(ConversionRecordStore.class);
        when(conversionRecordStore.platform()).thenReturn("involve");
        channelPromotionLinkRecordMapper = mock(ChannelPromotionLinkRecordMapper.class);
        tiktokEventsApiClient = mock(TiktokEventsApiClient.class);
        TiktokRequestRateLimiter rateLimiter = mock(TiktokRequestRateLimiter.class);
        when(rateLimiter.tryAcquireOrWait()).thenReturn(true);

        PostbackIntakeProperties intakeProperties = new PostbackIntakeProperties();
        intakeProperties.setNotifyStatuses(Arrays.asList("Pending", "Approved", "Paid"));
        InvolveConversionStatusResolver statusResolver = new InvolveConversionStatusResolver(intakeProperties);

        purchasePropertiesAssembler = mock(TiktokPurchasePropertiesAssembler.class);
        when(purchasePropertiesAssembler.assemble(any(ConversionRecord.class), anyString()))
                .thenReturn(new TiktokPurchaseEventProperties(
                        new BigDecimal("68.50"), "PHP", "ORDER-1", null, null, null, null, null));

        tiktokClickMatchService = mock(TiktokClickMatchService.class);

        notifyService = new TiktokConversionNotifyService(
                notifyProperties,
                new ConversionRecordStoreRegistry(Collections.<ConversionRecordStore>singletonList(conversionRecordStore)),
                channelPromotionLinkRecordMapper,
                tiktokEventsApiClient,
                rateLimiter,
                statusResolver,
                purchasePropertiesAssembler,
                new SheinOfferResolver(notifyProperties),
                tiktokClickMatchService,
                new TiktokSyncFailDetailAssembler());
    }

    @Test
    void reversedSheinPositiveStillSendsPurchase() {
        InvolveConversion conversion = pendingMatchedConversion();
        conversion.setOfferName("Shein Global - CPS");
        conversion.setReversedByConversionId("neg-11");
        stubPendingConversion(conversion, activeTiktokPromotion());
        when(tiktokEventsApiClient.sendPurchaseEvent(
                anyString(), anyString(), anyString(), anyLong(), anyString(),
                any(), any(), any(TiktokPurchaseEventProperties.class)))
                .thenReturn(TiktokEventsApiResult.success(200, "{\"code\":0}"));

        notifyService.runNotifyRound();

        verify(tiktokEventsApiClient).sendPurchaseEvent(
                eq("token-value"),
                eq("PIXELCODE"),
                eq("6dcd7afd-4a72-4c01-abb0-d744cc7435ea"),
                eq(Instant.parse("2026-12-24T10:00:00Z").getEpochSecond()),
                eq("ttclid-11"),
                isNull(),
                isNull(),
                any(TiktokPurchaseEventProperties.class));
        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.synced),
                eq(SyncErrorCode.none),
                isNull(),
                isNull(),
                isNull(),
                any(Instant.class),
                any(Instant.class));
    }

    @Test
    void negativeRefundIsSkipped() {
        InvolveConversion conversion = pendingMatchedConversion();
        conversion.setPayoutLocal(new BigDecimal("-68.50"));
        conversion.setSaleAmountLocal(new BigDecimal("-120.00"));
        stubPendingConversion(conversion, activeTiktokPromotion());

        notifyService.runNotifyRound();

        verify(tiktokEventsApiClient, never()).sendPurchaseEvent(
                anyString(), anyString(), anyString(), anyLong(), anyString(),
                any(), any(), any(TiktokPurchaseEventProperties.class));
        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.skipped),
                eq(SyncErrorCode.not_required),
                eq(SyncSkipReason.negative_amount),
                isNull(),
                isNull(),
                isNull(),
                any(Instant.class));
    }

    @Test
    void laterStatusIsSkippedWhenPurchaseAlreadySynced() {
        InvolveConversion conversion = pendingMatchedConversion();
        conversion.setStatus("Approved");
        stubPendingConversion(conversion, activeTiktokPromotion());
        when(conversionRecordStore.countSyncedByConversionId("conv-11", 11L)).thenReturn(1);

        notifyService.runNotifyRound();

        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.skipped),
                eq(SyncErrorCode.not_required),
                eq(SyncSkipReason.purchase_already_synced),
                isNull(),
                isNull(),
                isNull(),
                any(Instant.class));
    }

    @Test
    void missingChannelUserIsSkippedInsteadOfFailed() {
        InvolveConversion conversion = pendingMatchedConversion();
        conversion.setChannelUser(null);
        stubPendingConversion(conversion, activeTiktokPromotion());

        notifyService.runNotifyRound();

        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.skipped),
                eq(SyncErrorCode.not_required),
                eq(SyncSkipReason.missing_channel_user),
                isNull(),
                isNull(),
                isNull(),
                any(Instant.class));
    }

    @Test
    void missingFinalAdvertiserWritesFailReason() {
        InvolveConversion conversion = pendingMatchedConversion();
        ChannelPromotionLinkRecord promotion = activeTiktokPromotion();
        promotion.setFinalAdvertiser(null);
        stubPendingConversion(conversion, promotion);

        notifyService.runNotifyRound();

        verify(tiktokEventsApiClient, never()).sendPurchaseEvent(
                anyString(), anyString(), anyString(), anyLong(), anyString(),
                any(), any(), any(TiktokPurchaseEventProperties.class));
        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.failed),
                eq(SyncErrorCode.failed),
                isNull(),
                eq(SyncFailReason.missing_final_advertiser),
                isNull(),
                isNull(),
                any(Instant.class));
    }

    @Test
    void missingAccessTokenWritesFailReason() {
        InvolveConversion conversion = pendingMatchedConversion();
        ChannelPromotionLinkRecord promotion = activeTiktokPromotion();
        promotion.setTiktokAccessToken(null);
        stubPendingConversion(conversion, promotion);

        notifyService.runNotifyRound();

        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.failed),
                eq(SyncErrorCode.failed),
                isNull(),
                eq(SyncFailReason.missing_tiktok_access_token),
                isNull(),
                isNull(),
                any(Instant.class));
    }

    @Test
    void unmatchedClickWritesFailReasonAndMatchStatus() {
        InvolveConversion conversion = pendingMatchedConversion();
        conversion.setClickMatchStatus(ClickMatchStatus.tiktok_ads_postback_without_click_id);
        conversion.setTiktokClickId(null);
        stubPendingConversion(conversion, activeTiktokPromotion());

        notifyService.runNotifyRound();

        verify(tiktokClickMatchService).matchPostbackClick(conversion);
        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.failed),
                eq(SyncErrorCode.failed),
                isNull(),
                eq(SyncFailReason.click_not_matched),
                eq("tiktok_ads_postback_without_click_id"),
                isNull(),
                any(Instant.class));
    }

    @Test
    void sendsLocalPayoutCurrencyAndOurEventId() {
        InvolveConversion conversion = pendingMatchedConversion();
        stubPendingConversion(conversion, activeTiktokPromotion());
        when(tiktokEventsApiClient.sendPurchaseEvent(
                anyString(), anyString(), anyString(), anyLong(), anyString(),
                any(), any(), any(TiktokPurchaseEventProperties.class)))
                .thenReturn(TiktokEventsApiResult.success(200, "{\"code\":0}"));

        notifyService.runNotifyRound();

        verify(tiktokEventsApiClient).sendPurchaseEvent(
                eq("token-value"),
                eq("PIXELCODE"),
                eq("6dcd7afd-4a72-4c01-abb0-d744cc7435ea"),
                eq(Instant.parse("2026-12-24T10:00:00Z").getEpochSecond()),
                eq("ttclid-11"),
                isNull(),
                isNull(),
                any(TiktokPurchaseEventProperties.class));
        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.synced),
                eq(SyncErrorCode.none),
                isNull(),
                isNull(),
                isNull(),
                any(Instant.class),
                any(Instant.class));
    }

    @Test
    void missingLocalPayoutWritesFailReason() {
        InvolveConversion conversion = pendingMatchedConversion();
        stubPendingConversion(conversion, activeTiktokPromotion());
        when(purchasePropertiesAssembler.assemble(eq(conversion), anyString()))
                .thenReturn(new TiktokPurchaseEventProperties(
                        null, "PHP", "ORDER-1", null, null, null, null, null));

        notifyService.runNotifyRound();

        verify(tiktokEventsApiClient, never()).sendPurchaseEvent(
                anyString(), anyString(), anyString(), anyLong(), anyString(),
                any(), any(), any(TiktokPurchaseEventProperties.class));
        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.failed),
                eq(SyncErrorCode.failed),
                isNull(),
                eq(SyncFailReason.missing_payout_local),
                isNull(),
                isNull(),
                any(Instant.class));
    }

    @Test
    void missingConversionCurrencyWritesFailReason() {
        InvolveConversion conversion = pendingMatchedConversion();
        stubPendingConversion(conversion, activeTiktokPromotion());
        when(purchasePropertiesAssembler.assemble(eq(conversion), anyString()))
                .thenReturn(new TiktokPurchaseEventProperties(
                        new BigDecimal("68.50"), null, "ORDER-1", null, null, null, null, null));

        notifyService.runNotifyRound();

        verify(tiktokEventsApiClient, never()).sendPurchaseEvent(
                anyString(), anyString(), anyString(), anyLong(), anyString(),
                any(), any(), any(TiktokPurchaseEventProperties.class));
        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.failed),
                eq(SyncErrorCode.failed),
                isNull(),
                eq(SyncFailReason.missing_conversion_currency),
                isNull(),
                isNull(),
                any(Instant.class));
    }

    @Test
    void missingEventIdWritesFailReason() {
        InvolveConversion conversion = pendingMatchedConversion();
        conversion.setEventId(null);
        stubPendingConversion(conversion, activeTiktokPromotion());

        notifyService.runNotifyRound();

        verify(tiktokEventsApiClient, never()).sendPurchaseEvent(
                anyString(), anyString(), anyString(), anyLong(), anyString(),
                any(), any(), any(TiktokPurchaseEventProperties.class));
        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.failed),
                eq(SyncErrorCode.failed),
                isNull(),
                eq(SyncFailReason.missing_event_id),
                isNull(),
                isNull(),
                any(Instant.class));
    }

    @Test
    void tiktokApiFailureWritesFailReasonAndDetail() {
        InvolveConversion conversion = pendingMatchedConversion();
        stubPendingConversion(conversion, activeTiktokPromotion());
        when(tiktokEventsApiClient.sendPurchaseEvent(
                anyString(), anyString(), anyString(), anyLong(), anyString(),
                any(), any(), any(TiktokPurchaseEventProperties.class)))
                .thenReturn(TiktokEventsApiResult.failed(400, "{\"code\":40002,\"message\":\"Invalid ttclid\"}"));

        notifyService.runNotifyRound();

        verify(conversionRecordStore).updateSyncOutcome(
                eq(11L),
                eq(SyncStatus.failed),
                eq(SyncErrorCode.failed),
                isNull(),
                eq(SyncFailReason.tiktok_api_failed),
                eq("http_status=400, tiktok_code=40002, message=Invalid ttclid"),
                isNull(),
                any(Instant.class));
    }

    private void stubPendingConversion(InvolveConversion conversion, ChannelPromotionLinkRecord promotion) {
        when(conversionRecordStore.findPendingForNotify(any(Instant.class), anyInt()))
                .thenReturn(Collections.<biz.bidderdesk.postback.domain.ConversionRecord>singletonList(conversion));
        when(channelPromotionLinkRecordMapper.findByChannelUser("br1224")).thenReturn(promotion);
    }

    private InvolveConversion pendingMatchedConversion() {
        InvolveConversion conversion = new InvolveConversion();
        conversion.setId(11L);
        conversion.setEventId("6dcd7afd-4a72-4c01-abb0-d744cc7435ea");
        conversion.setConversionId("conv-11");
        conversion.setOfferName("Shopee VN");
        conversion.setStatus("Pending");
        conversion.setPayoutLocal(new BigDecimal("68.50"));
        conversion.setConversionCurrency("PHP");
        conversion.setUsdPayout(new BigDecimal("1.00"));
        conversion.setPlatform("involve");
        conversion.setChannelUser("br1224");
        conversion.setAffiliateSub1("br1224");
        conversion.setDatetimeConversion(Instant.parse("2026-12-24T10:00:00Z"));
        conversion.setCreatedAt(Instant.parse("2026-12-24T10:00:00Z"));
        conversion.setClickMatchStatus(ClickMatchStatus.matched);
        conversion.setTiktokClickId("ttclid-11");
        conversion.setSyncStatus(SyncStatus.pending);
        return conversion;
    }

    private ChannelPromotionLinkRecord activeTiktokPromotion() {
        ChannelPromotionLinkRecord promotion = new ChannelPromotionLinkRecord();
        promotion.setChannelUser("br1224");
        promotion.setTrafficType("tiktok_ads");
        promotion.setStatus("active");
        promotion.setFinalAdvertiser("shopee");
        promotion.setTiktokEventSourceId("PIXELCODE");
        promotion.setTiktokAccessToken("token-value");
        return promotion;
    }
}
