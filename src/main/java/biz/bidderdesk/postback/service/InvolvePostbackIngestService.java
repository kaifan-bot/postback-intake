package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.domain.InvolveConversion;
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
    private final BillableStatusResolver billableStatusResolver;
    private final InvolveConversionMapper involveConversionMapper;

    public InvolvePostbackIngestService(InvolvePostbackParameterParser involvePostbackParameterParser,
                                        BillableStatusResolver billableStatusResolver,
                                        InvolveConversionMapper involveConversionMapper) {
        this.involvePostbackParameterParser = involvePostbackParameterParser;
        this.billableStatusResolver = billableStatusResolver;
        this.involveConversionMapper = involveConversionMapper;
    }

    @Transactional
    public InvolveConversion ingest(ApiClient apiClient,
                                    String requestId,
                                    Map<String, String> queryParameters) throws InvolvePostbackParseException {
        InvolveConversion parsed = involvePostbackParameterParser.parse(queryParameters);
        Instant now = Instant.now();

        InvolveConversion existing = involveConversionMapper.findByConversionId(parsed.getConversionId());
        SyncStatus resolvedSyncStatus = billableStatusResolver.resolveSyncStatus(parsed.getStatus());
        String resolvedSyncError = billableStatusResolver.resolveSyncError(parsed.getStatus());

        if (existing == null) {
            parsed.setApiClientId(apiClient.getId());
            parsed.setRequestId(requestId);
            parsed.setSyncStatus(resolvedSyncStatus);
            parsed.setSyncError(resolvedSyncError);
            parsed.setCreatedAt(now);
            parsed.setUpdatedAt(now);
            involveConversionMapper.insert(parsed);
            LOGGER.info("inserted involve conversion conversionId={} syncStatus={}",
                    parsed.getConversionId(), parsed.getSyncStatus());
            return parsed;
        }

        applyBusinessFields(existing, parsed);
        existing.setApiClientId(apiClient.getId());
        existing.setRequestId(requestId);
        existing.setUpdatedAt(now);

        if (existing.getSyncStatus() == SyncStatus.synced) {
            // Keep synced; still refresh Involve business fields.
            existing.setSyncError(null);
        } else if (resolvedSyncStatus == SyncStatus.pending) {
            existing.setSyncStatus(SyncStatus.pending);
            existing.setSyncError(null);
        } else {
            existing.setSyncStatus(SyncStatus.skipped);
            existing.setSyncError(resolvedSyncError);
        }

        involveConversionMapper.updateByConversionId(existing);
        LOGGER.info("updated involve conversion conversionId={} syncStatus={}",
                existing.getConversionId(), existing.getSyncStatus());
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
