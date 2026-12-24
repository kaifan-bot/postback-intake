package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.click.service.TiktokClickMatchService;
import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.domain.ClickMatchStatus;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
public class InvolvePostbackIngestService {

    private static final Logger LOGGER = LoggerFactory.getLogger(InvolvePostbackIngestService.class);

    private final InvolvePostbackParameterParser involvePostbackParameterParser;
    private final InvolveConversionStatusResolver involveConversionStatusResolver;
    private final InvolveConversionMapper involveConversionMapper;
    private final TiktokClickMatchService tiktokClickMatchService;

    public InvolvePostbackIngestService(InvolvePostbackParameterParser involvePostbackParameterParser,
                                        InvolveConversionStatusResolver involveConversionStatusResolver,
                                        InvolveConversionMapper involveConversionMapper,
                                        TiktokClickMatchService tiktokClickMatchService) {
        this.involvePostbackParameterParser = involvePostbackParameterParser;
        this.involveConversionStatusResolver = involveConversionStatusResolver;
        this.involveConversionMapper = involveConversionMapper;
        this.tiktokClickMatchService = tiktokClickMatchService;
    }

    @Transactional
    public InvolveConversion ingest(ApiClient apiClient,
                                    String requestId,
                                    Map<String, String> queryParameters) throws InvolvePostbackParseException {
        InvolveConversion parsed = involvePostbackParameterParser.parse(queryParameters);
        Instant now = Instant.now();

        InvolveConversion existing = involveConversionMapper.findByConversionId(parsed.getConversionId());
        SyncStatus resolvedSyncStatus = involveConversionStatusResolver.resolveSyncStatus(parsed.getStatus());
        SyncErrorCode resolvedSyncError = involveConversionStatusResolver.resolveSyncError(parsed.getStatus());

        if (existing == null) {
            parsed.setApiClientId(apiClient.getId());
            parsed.setRequestId(requestId);
            parsed.setSyncStatus(resolvedSyncStatus);
            parsed.setSyncError(resolvedSyncError);
            parsed.setCreatedAt(now);
            parsed.setUpdatedAt(now);
            tiktokClickMatchService.matchPostbackClick(parsed);
            involveConversionMapper.insert(parsed);
            LOGGER.info("inserted involve conversion conversionId={} syncStatus={} clickMatchStatus={}",
                    parsed.getConversionId(), parsed.getSyncStatus(), parsed.getClickMatchStatus());
            return parsed;
        }

        boolean alreadyMatched = existing.getClickMatchStatus() == ClickMatchStatus.matched;
        applyBusinessFields(existing, parsed);
        existing.setApiClientId(apiClient.getId());
        existing.setRequestId(requestId);
        existing.setUpdatedAt(now);
        if (!alreadyMatched) {
            tiktokClickMatchService.matchPostbackClick(existing);
        }

        if (existing.getSyncStatus() == SyncStatus.synced) {
            // 已经回传过的记录保持 synced，后续 Approved / Rejected 只刷新 Involve 字段。
            existing.setSyncError(SyncErrorCode.none);
        } else if (resolvedSyncStatus == SyncStatus.pending) {
            existing.setSyncStatus(SyncStatus.pending);
            // 等待业务 B，通知完成前不写同步结果。
            existing.setSyncError(null);
        } else {
            existing.setSyncStatus(SyncStatus.skipped);
            existing.setSyncError(SyncErrorCode.not_required);
        }

        involveConversionMapper.updateByConversionId(existing);
        LOGGER.info("updated involve conversion conversionId={} syncStatus={} clickMatchStatus={}",
                existing.getConversionId(), existing.getSyncStatus(), existing.getClickMatchStatus());
        return existing;
    }

    private void applyBusinessFields(InvolveConversion target, InvolveConversion source) {
        target.setOrderId(source.getOrderId());
        target.setOfferId(source.getOfferId());
        target.setOfferName(source.getOfferName());
        target.setDatetimeConversion(source.getDatetimeConversion());
        target.setDatetimeConversionUpdated(source.getDatetimeConversionUpdated());
        target.setStatus(source.getStatus());
        target.setUsdPayout(source.getUsdPayout());
        target.setUsdSaleAmount(source.getUsdSaleAmount());
        target.setAffiliateSub1(source.getAffiliateSub1());
        target.setAffiliateSub2(source.getAffiliateSub2());
        target.setAffiliateSub3(source.getAffiliateSub3());
        target.setAffiliateSub4(source.getAffiliateSub4());
        target.setAdvertiserSub1(source.getAdvertiserSub1());
        target.setAdvertiserSub2(source.getAdvertiserSub2());
        target.setAdvertiserSub3(source.getAdvertiserSub3());
        target.setAdvertiserSub4(source.getAdvertiserSub4());
        target.setAdvertiserSub5(source.getAdvertiserSub5());
        target.setOfferStatus(source.getOfferStatus());
    }
}
