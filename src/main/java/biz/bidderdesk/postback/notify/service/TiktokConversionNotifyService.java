package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.click.service.TiktokClickMatchService;
import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ClickMatchStatus;
import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncFailReason;
import biz.bidderdesk.postback.domain.SyncSkipReason;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import biz.bidderdesk.postback.notify.support.TiktokEventsApiClient;
import biz.bidderdesk.postback.notify.support.TiktokEventsApiResult;
import biz.bidderdesk.postback.notify.support.TiktokPurchaseEventProperties;
import biz.bidderdesk.postback.notify.support.TiktokRequestRateLimiter;
import biz.bidderdesk.postback.notify.support.TiktokSyncFailDetailAssembler;
import biz.bidderdesk.postback.service.ConversionRecordStore;
import biz.bidderdesk.postback.service.ConversionRecordStoreRegistry;
import biz.bidderdesk.postback.service.InvolveConversionStatusResolver;
import biz.bidderdesk.postback.service.SheinOfferResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 业务 B 编排：扫描各平台待通知转化并回传 TikTok。
 * 与平台入库隔离。
 */
@Service
public class TiktokConversionNotifyService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TiktokConversionNotifyService.class);

    public static final String TRAFFIC_TYPE_TIKTOK_ADS = "tiktok_ads";
    public static final String PROMOTION_STATUS_ACTIVE = "active";

    private final TiktokNotifyProperties tiktokNotifyProperties;
    private final ConversionRecordStoreRegistry conversionRecordStoreRegistry;
    private final ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper;
    private final TiktokEventsApiClient tiktokEventsApiClient;
    private final TiktokRequestRateLimiter tiktokRequestRateLimiter;
    private final InvolveConversionStatusResolver involveConversionStatusResolver;
    private final TiktokPurchasePropertiesAssembler tiktokPurchasePropertiesAssembler;
    private final SheinOfferResolver sheinOfferResolver;
    private final TiktokClickMatchService tiktokClickMatchService;
    private final TiktokSyncFailDetailAssembler tiktokSyncFailDetailAssembler;

    public TiktokConversionNotifyService(TiktokNotifyProperties tiktokNotifyProperties,
                                         ConversionRecordStoreRegistry conversionRecordStoreRegistry,
                                         ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper,
                                         TiktokEventsApiClient tiktokEventsApiClient,
                                         TiktokRequestRateLimiter tiktokRequestRateLimiter,
                                         InvolveConversionStatusResolver involveConversionStatusResolver,
                                         TiktokPurchasePropertiesAssembler tiktokPurchasePropertiesAssembler,
                                         SheinOfferResolver sheinOfferResolver,
                                         TiktokClickMatchService tiktokClickMatchService,
                                         TiktokSyncFailDetailAssembler tiktokSyncFailDetailAssembler) {
        this.tiktokNotifyProperties = tiktokNotifyProperties;
        this.conversionRecordStoreRegistry = conversionRecordStoreRegistry;
        this.channelPromotionLinkRecordMapper = channelPromotionLinkRecordMapper;
        this.tiktokEventsApiClient = tiktokEventsApiClient;
        this.tiktokRequestRateLimiter = tiktokRequestRateLimiter;
        this.involveConversionStatusResolver = involveConversionStatusResolver;
        this.tiktokPurchasePropertiesAssembler = tiktokPurchasePropertiesAssembler;
        this.sheinOfferResolver = sheinOfferResolver;
        this.tiktokClickMatchService = tiktokClickMatchService;
        this.tiktokSyncFailDetailAssembler = tiktokSyncFailDetailAssembler;
    }

    public void runNotifyRound() {
        if (!tiktokNotifyProperties.isEnabled()) {
            LOGGER.info("tiktok notify disabled, skip round");
            return;
        }
        if (tiktokRequestRateLimiter.isInCooldown()) {
            LOGGER.info("tiktok notify in cooldown, skip round");
            return;
        }

        Instant lookbackStart = Instant.now().minus(tiktokNotifyProperties.getLookbackDays(), ChronoUnit.DAYS);
        for (ConversionRecordStore conversionRecordStore : conversionRecordStoreRegistry.listStores()) {
            boolean continueScanning = scanStore(conversionRecordStore, lookbackStart);
            if (!continueScanning) {
                return;
            }
        }
    }

    private boolean scanStore(ConversionRecordStore conversionRecordStore, Instant lookbackStart) {
        int processedBatchCount = 0;
        while (processedBatchCount < tiktokNotifyProperties.getMaxBatchesPerRun()) {
            if (tiktokRequestRateLimiter.isInCooldown()) {
                LOGGER.warn("tiktok notify entered cooldown, stop current round");
                return false;
            }

            List<ConversionRecord> pendingBatch = conversionRecordStore.findPendingForNotify(
                    lookbackStart,
                    tiktokNotifyProperties.getBatchSize());
            if (pendingBatch == null || pendingBatch.isEmpty()) {
                LOGGER.info("tiktok notify no pending conversions platform={} lookbackStart={}",
                        conversionRecordStore.platform(), lookbackStart);
                return true;
            }

            processedBatchCount++;
            LOGGER.info("tiktok notify batch start platform={} batchIndex={} size={}",
                    conversionRecordStore.platform(), processedBatchCount, pendingBatch.size());

            for (ConversionRecord conversionRecord : pendingBatch) {
                boolean continueSending = processOneConversion(conversionRecordStore, conversionRecord);
                if (!continueSending) {
                    LOGGER.warn("tiktok notify stop round after conversionId={}",
                            conversionRecord.getConversionId());
                    return false;
                }
            }

            if (pendingBatch.size() < tiktokNotifyProperties.getBatchSize()) {
                return true;
            }
        }

        LOGGER.info("tiktok notify reached maxBatchesPerRun={} platform={}",
                tiktokNotifyProperties.getMaxBatchesPerRun(), conversionRecordStore.platform());
        return true;
    }

    /**
     * @return 当前这一轮应停止时返回 false（冷却或限流）
     */
    private boolean processOneConversion(ConversionRecordStore conversionRecordStore,
                                         ConversionRecord conversionRecord) {
        Instant now = Instant.now();
        if (sheinOfferResolver.isNegativeAmount(conversionRecord)) {
            markSkipped(conversionRecordStore, conversionRecord.getId(), now, SyncSkipReason.negative_amount);
            return true;
        }
        if (!involveConversionStatusResolver.isNotifyEligible(conversionRecord.getStatus())) {
            markSkipped(conversionRecordStore, conversionRecord.getId(), now, SyncSkipReason.status_not_eligible);
            return true;
        }
        if (conversionRecordStore.countSyncedByConversionId(
                conversionRecord.getConversionId(), conversionRecord.getId()) > 0) {
            markSkipped(conversionRecordStore, conversionRecord.getId(), now, SyncSkipReason.purchase_already_synced);
            return true;
        }
        String channelUser = conversionRecord.getChannelUser();

        if (!StringUtils.hasText(channelUser)) {
            markSkipped(conversionRecordStore, conversionRecord.getId(), now, SyncSkipReason.missing_channel_user);
            return true;
        }

        ChannelPromotionLinkRecord promotionLinkRecord =
                channelPromotionLinkRecordMapper.findByChannelUser(channelUser.trim());
        if (promotionLinkRecord == null
                || !PROMOTION_STATUS_ACTIVE.equalsIgnoreCase(promotionLinkRecord.getStatus())) {
            LOGGER.warn("tiktok notify skipped conversionId={} channelUser={} reason=promotion_not_configured hint=configure this promotion to requeue skipped postbacks",
                    conversionRecord.getConversionId(), channelUser);
            markSkipped(conversionRecordStore, conversionRecord.getId(), now, SyncSkipReason.promotion_not_configured);
            return true;
        }

        if (!TRAFFIC_TYPE_TIKTOK_ADS.equalsIgnoreCase(promotionLinkRecord.getTrafficType())) {
            markSkipped(conversionRecordStore, conversionRecord.getId(), now, SyncSkipReason.promotion_not_tiktok_ads);
            return true;
        }

        if (!StringUtils.hasText(promotionLinkRecord.getFinalAdvertiser())) {
            markFailed(conversionRecordStore, conversionRecord.getId(), now, SyncFailReason.missing_final_advertiser, null);
            return true;
        }

        if (conversionRecord.getClickMatchStatus() != ClickMatchStatus.matched) {
            tiktokClickMatchService.matchPostbackClick(conversionRecord);
            conversionRecord.setUpdatedAt(now);
            conversionRecordStore.updateClickMatch(conversionRecord);
        }

        String tiktokClickId;
        String clientIpAddress = null;
        String userAgent = null;
        ClickMatchStatus clickMatchStatus = conversionRecord.getClickMatchStatus();
        if (clickMatchStatus == ClickMatchStatus.matched) {
            tiktokClickId = conversionRecord.getTiktokClickId();
            clientIpAddress = conversionRecord.getClientIpAddress();
            userAgent = conversionRecord.getUserAgent();
            if (!StringUtils.hasText(tiktokClickId)) {
                markFailed(conversionRecordStore, conversionRecord.getId(), now,
                        SyncFailReason.matched_click_missing_ttclid, null);
                return true;
            }
        } else if (clickMatchStatus != null) {
            markFailed(conversionRecordStore, conversionRecord.getId(), now,
                    SyncFailReason.click_not_matched, clickMatchStatus.name());
            return true;
        } else {
            markFailed(conversionRecordStore, conversionRecord.getId(), now, SyncFailReason.missing_ttclid, null);
            return true;
        }

        if (!StringUtils.hasText(promotionLinkRecord.getTiktokEventSourceId())) {
            markFailed(conversionRecordStore, conversionRecord.getId(), now,
                    SyncFailReason.missing_tiktok_event_source_id, null);
            return true;
        }

        String accessToken = promotionLinkRecord.getTiktokAccessToken();
        if (!StringUtils.hasText(accessToken)) {
            markFailed(conversionRecordStore, conversionRecord.getId(), now,
                    SyncFailReason.missing_tiktok_access_token, null);
            return true;
        }

        try {
            boolean acquired = tiktokRequestRateLimiter.tryAcquireOrWait();
            if (!acquired) {
                return false;
            }
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            LOGGER.warn("tiktok notify interrupted while waiting for rate limiter");
            return false;
        }

        TiktokPurchaseEventProperties purchaseEventProperties =
                tiktokPurchasePropertiesAssembler.assemble(
                        conversionRecord, promotionLinkRecord.getFinalAdvertiser());
        if (purchaseEventProperties == null || purchaseEventProperties.getPayout() == null) {
            markFailed(conversionRecordStore, conversionRecord.getId(), now, SyncFailReason.missing_payout_local, null);
            return true;
        }
        if (!StringUtils.hasText(purchaseEventProperties.getConversionCurrency())) {
            markFailed(conversionRecordStore, conversionRecord.getId(), now,
                    SyncFailReason.missing_conversion_currency, null);
            return true;
        }
        if (!StringUtils.hasText(conversionRecord.getEventId())) {
            markFailed(conversionRecordStore, conversionRecord.getId(), now, SyncFailReason.missing_event_id, null);
            return true;
        }

        long eventTimeEpochSeconds = conversionRecord.getDatetimeConversion().getEpochSecond();
        TiktokEventsApiResult apiResult = tiktokEventsApiClient.sendPurchaseEvent(
                accessToken,
                promotionLinkRecord.getTiktokEventSourceId(),
                conversionRecord.getEventId().trim(),
                eventTimeEpochSeconds,
                tiktokClickId.trim(),
                clientIpAddress,
                userAgent,
                purchaseEventProperties);

        if (apiResult.getOutcome() == TiktokEventsApiResult.Outcome.SUCCESS) {
            conversionRecordStore.updateSyncOutcome(
                    conversionRecord.getId(),
                    SyncStatus.synced,
                    SyncErrorCode.none,
                    null,
                    null,
                    null,
                    now,
                    now);
            return true;
        }

        if (apiResult.getOutcome() == TiktokEventsApiResult.Outcome.RATE_LIMITED) {
            tiktokRequestRateLimiter.enterCooldown(apiResult.getRetryAfterMilliseconds());
            LOGGER.warn("tiktok rate limited, enter cooldown conversionId={} retryAfterMilliseconds={}",
                    conversionRecord.getConversionId(), apiResult.getRetryAfterMilliseconds());
            return false;
        }

        markFailed(conversionRecordStore, conversionRecord.getId(), now, SyncFailReason.tiktok_api_failed,
                tiktokSyncFailDetailAssembler.assemble(apiResult));
        return true;
    }

    private void markSkipped(ConversionRecordStore conversionRecordStore,
                             Long conversionRowId,
                             Instant now,
                             SyncSkipReason syncSkipReason) {
        conversionRecordStore.updateSyncOutcome(
                conversionRowId, SyncStatus.skipped, SyncErrorCode.not_required, syncSkipReason,
                null, null, null, now);
    }

    private void markFailed(ConversionRecordStore conversionRecordStore,
                            Long conversionRowId,
                            Instant now,
                            SyncFailReason syncFailReason,
                            String syncFailDetail) {
        LOGGER.warn("tiktok notify mark failed id={} reason={} detail={}",
                conversionRowId, syncFailReason, syncFailDetail);
        conversionRecordStore.updateSyncOutcome(
                conversionRowId, SyncStatus.failed, SyncErrorCode.failed, null,
                syncFailReason, syncFailDetail, null, now);
    }
}
