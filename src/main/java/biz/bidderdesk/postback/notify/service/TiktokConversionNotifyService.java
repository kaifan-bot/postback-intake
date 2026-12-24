package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ClickMatchStatus;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import biz.bidderdesk.postback.notify.support.TiktokEventsApiClient;
import biz.bidderdesk.postback.notify.support.TiktokEventsApiResult;
import biz.bidderdesk.postback.notify.support.TiktokRequestRateLimiter;
import biz.bidderdesk.postback.service.InvolveConversionStatusResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 业务 B 编排：扫描待通知转化并回传 TikTok。
 * 与 Involve 入库（业务 A）隔离。
 */
@Service
public class TiktokConversionNotifyService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TiktokConversionNotifyService.class);

    public static final String TRAFFIC_TYPE_TIKTOK_ADS = "tiktok_ads";
    public static final String PROMOTION_STATUS_ACTIVE = "active";

    private final TiktokNotifyProperties tiktokNotifyProperties;
    private final InvolveConversionMapper involveConversionMapper;
    private final ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper;
    private final PromotionAffiliateFieldResolver promotionAffiliateFieldResolver;
    private final TiktokEventsApiClient tiktokEventsApiClient;
    private final TiktokRequestRateLimiter tiktokRequestRateLimiter;
    private final InvolveConversionStatusResolver involveConversionStatusResolver;
    private final TiktokPurchasePropertiesAssembler tiktokPurchasePropertiesAssembler;

    public TiktokConversionNotifyService(TiktokNotifyProperties tiktokNotifyProperties,
                                         InvolveConversionMapper involveConversionMapper,
                                         ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper,
                                         PromotionAffiliateFieldResolver promotionAffiliateFieldResolver,
                                         TiktokEventsApiClient tiktokEventsApiClient,
                                         TiktokRequestRateLimiter tiktokRequestRateLimiter,
                                         InvolveConversionStatusResolver involveConversionStatusResolver,
                                         TiktokPurchasePropertiesAssembler tiktokPurchasePropertiesAssembler) {
        this.tiktokNotifyProperties = tiktokNotifyProperties;
        this.involveConversionMapper = involveConversionMapper;
        this.channelPromotionLinkRecordMapper = channelPromotionLinkRecordMapper;
        this.promotionAffiliateFieldResolver = promotionAffiliateFieldResolver;
        this.tiktokEventsApiClient = tiktokEventsApiClient;
        this.tiktokRequestRateLimiter = tiktokRequestRateLimiter;
        this.involveConversionStatusResolver = involveConversionStatusResolver;
        this.tiktokPurchasePropertiesAssembler = tiktokPurchasePropertiesAssembler;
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
        int processedBatchCount = 0;

        while (processedBatchCount < tiktokNotifyProperties.getMaxBatchesPerRun()) {
            if (tiktokRequestRateLimiter.isInCooldown()) {
                LOGGER.warn("tiktok notify entered cooldown, stop current round");
                return;
            }

            List<InvolveConversion> pendingBatch = involveConversionMapper.findPendingForNotify(
                    lookbackStart, tiktokNotifyProperties.getBatchSize());
            if (pendingBatch == null || pendingBatch.isEmpty()) {
                LOGGER.info("tiktok notify no pending conversions lookbackStart={}", lookbackStart);
                return;
            }

            processedBatchCount++;
            LOGGER.info("tiktok notify batch start batchIndex={} size={}", processedBatchCount, pendingBatch.size());

            for (InvolveConversion involveConversion : pendingBatch) {
                boolean continueSending = processOneConversion(involveConversion);
                if (!continueSending) {
                    LOGGER.warn("tiktok notify stop round after conversionId={}",
                            involveConversion.getConversionId());
                    return;
                }
            }

            if (pendingBatch.size() < tiktokNotifyProperties.getBatchSize()) {
                return;
            }
        }

        LOGGER.info("tiktok notify reached maxBatchesPerRun={}", tiktokNotifyProperties.getMaxBatchesPerRun());
    }

    /**
     * @return 当前这一轮应停止时返回 false（冷却或限流）
     */
    private boolean processOneConversion(InvolveConversion involveConversion) {
        Instant now = Instant.now();
        if (!involveConversionStatusResolver.isNotifyEligible(involveConversion.getStatus())) {
            markSkippedNotRequired(involveConversion.getId(), now);
            return true;
        }
        String channelUser = involveConversion.getAffiliateSub1();

        if (!StringUtils.hasText(channelUser)) {
            markFailed(involveConversion.getId(), now, "missing channel_user (affiliate_sub1)");
            return true;
        }

        ChannelPromotionLinkRecord promotionLinkRecord =
                channelPromotionLinkRecordMapper.findByChannelUser(channelUser.trim());
        if (promotionLinkRecord == null
                || !PROMOTION_STATUS_ACTIVE.equalsIgnoreCase(promotionLinkRecord.getStatus())) {
            markSkippedNotRequired(involveConversion.getId(), now);
            return true;
        }

        if (!TRAFFIC_TYPE_TIKTOK_ADS.equalsIgnoreCase(promotionLinkRecord.getTrafficType())) {
            markSkippedNotRequired(involveConversion.getId(), now);
            return true;
        }

        String tiktokClickId;
        String clientIpAddress = null;
        String userAgent = null;
        ClickMatchStatus clickMatchStatus = involveConversion.getClickMatchStatus();
        if (clickMatchStatus == ClickMatchStatus.matched) {
            tiktokClickId = involveConversion.getTiktokClickId();
            clientIpAddress = involveConversion.getClientIpAddress();
            userAgent = involveConversion.getUserAgent();
            if (!StringUtils.hasText(tiktokClickId)) {
                markFailed(involveConversion.getId(), now, "matched click missing ttclid");
                return true;
            }
        } else if (clickMatchStatus != null) {
            markFailed(involveConversion.getId(), now, "click match " + clickMatchStatus.name());
            return true;
        } else {
            tiktokClickId = promotionAffiliateFieldResolver.resolveTiktokClickId(
                    involveConversion, promotionLinkRecord);
            if (!StringUtils.hasText(tiktokClickId)) {
                markFailed(involveConversion.getId(), now, "missing ttclid");
                return true;
            }
        }

        if (!StringUtils.hasText(promotionLinkRecord.getTiktokEventSourceId())) {
            markFailed(involveConversion.getId(), now, "missing tiktok_event_source_id");
            return true;
        }

        String accessToken = promotionLinkRecord.getTiktokAccessToken();
        if (!StringUtils.hasText(accessToken)) {
            markFailed(involveConversion.getId(), now, "missing tiktok_access_token");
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

        long eventTimeEpochSeconds = involveConversion.getDatetimeConversion().getEpochSecond();
        TiktokEventsApiResult apiResult = tiktokEventsApiClient.sendPurchaseEvent(
                accessToken,
                promotionLinkRecord.getTiktokEventSourceId(),
                involveConversion.getConversionId(),
                eventTimeEpochSeconds,
                tiktokClickId.trim(),
                clientIpAddress,
                userAgent,
                tiktokPurchasePropertiesAssembler.assemble(involveConversion));

        if (apiResult.getOutcome() == TiktokEventsApiResult.Outcome.SUCCESS) {
            involveConversionMapper.updateSyncOutcome(
                    involveConversion.getId(),
                    SyncStatus.synced,
                    SyncErrorCode.none,
                    now,
                    now);
            return true;
        }

        if (apiResult.getOutcome() == TiktokEventsApiResult.Outcome.RATE_LIMITED) {
            tiktokRequestRateLimiter.enterCooldown(apiResult.getRetryAfterMilliseconds());
            LOGGER.warn("tiktok rate limited, enter cooldown conversionId={} retryAfterMilliseconds={}",
                    involveConversion.getConversionId(), apiResult.getRetryAfterMilliseconds());
            // 保持 pending，不改同步字段
            return false;
        }

        markFailed(involveConversion.getId(), now,
                "tiktok api failed httpStatus=" + apiResult.getHttpStatusCode());
        return true;
    }

    private void markSkippedNotRequired(Long conversionRowId, Instant now) {
        involveConversionMapper.updateSyncOutcome(
                conversionRowId, SyncStatus.skipped, SyncErrorCode.not_required, null, now);
    }

    private void markFailed(Long conversionRowId, Instant now, String reason) {
        LOGGER.warn("tiktok notify mark failed id={} reason={}", conversionRowId, reason);
        involveConversionMapper.updateSyncOutcome(
                conversionRowId, SyncStatus.failed, SyncErrorCode.failed, null, now);
    }
}
