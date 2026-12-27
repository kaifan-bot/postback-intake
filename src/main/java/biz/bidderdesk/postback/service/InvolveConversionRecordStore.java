package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.PromotionNotConfiguredAlert;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncFailAlert;
import biz.bidderdesk.postback.domain.SyncFailReason;
import biz.bidderdesk.postback.domain.SyncSkipReason;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class InvolveConversionRecordStore implements ConversionRecordStore {

    private final InvolveConversionMapper involveConversionMapper;

    public InvolveConversionRecordStore(InvolveConversionMapper involveConversionMapper) {
        this.involveConversionMapper = involveConversionMapper;
    }

    @Override
    public String platform() {
        return InvolvePostbackIngestService.PLATFORM;
    }

    @Override
    public List<ConversionRecord> findPendingForNotify(Instant lookbackStart, int batchSize) {
        List<InvolveConversion> pendingConversions =
                involveConversionMapper.findPendingForNotify(lookbackStart, batchSize);
        if (pendingConversions == null || pendingConversions.isEmpty()) {
            return Collections.emptyList();
        }
        List<ConversionRecord> conversionRecords = new ArrayList<ConversionRecord>();
        for (InvolveConversion involveConversion : pendingConversions) {
            involveConversion.setPlatform(InvolvePostbackIngestService.PLATFORM);
            conversionRecords.add(involveConversion);
        }
        return conversionRecords;
    }

    @Override
    public int countSyncedByConversionId(String conversionId, Long excludedId) {
        return involveConversionMapper.countSyncedByConversionId(conversionId, excludedId);
    }

    @Override
    public int updateSyncOutcome(Long id,
                                 SyncStatus syncStatus,
                                 SyncErrorCode syncError,
                                 SyncSkipReason syncSkipReason,
                                 SyncFailReason syncFailReason,
                                 String syncFailDetail,
                                 Instant syncedAt,
                                 Instant updatedAt) {
        return involveConversionMapper.updateSyncOutcome(
                id, syncStatus, syncError, syncSkipReason, syncFailReason, syncFailDetail, syncedAt, updatedAt);
    }

    @Override
    public int updateClickMatch(ConversionRecord conversionRecord) {
        return involveConversionMapper.updateClickMatch(conversionRecord);
    }

    @Override
    public int requeuePromotionNotConfigured(String channelUser, Instant lookbackStart, Instant updatedAt) {
        return involveConversionMapper.requeuePromotionNotConfigured(channelUser, lookbackStart, updatedAt);
    }

    @Override
    public int countPromotionNotConfigured(String channelUser, Instant lookbackStart) {
        return involveConversionMapper.countPromotionNotConfigured(channelUser, lookbackStart);
    }

    @Override
    public List<PromotionNotConfiguredAlert> findPromotionNotConfiguredAlerts(Instant lookbackStart) {
        return involveConversionMapper.findPromotionNotConfiguredAlerts(lookbackStart);
    }

    @Override
    public List<SyncFailAlert> findSyncFailAlerts(Instant lookbackStart) {
        return involveConversionMapper.findSyncFailAlerts(lookbackStart);
    }
}
