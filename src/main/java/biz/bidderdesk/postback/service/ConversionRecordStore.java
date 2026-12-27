package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.PromotionNotConfiguredAlert;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncFailAlert;
import biz.bidderdesk.postback.domain.SyncFailReason;
import biz.bidderdesk.postback.domain.SyncSkipReason;
import biz.bidderdesk.postback.domain.SyncStatus;

import java.time.Instant;
import java.util.List;

/**
 * 一个联盟平台自己的转化表。通知、点击回写和推广回扫只走这些公共方法。
 */
public interface ConversionRecordStore {

    String platform();

    List<ConversionRecord> findPendingForNotify(Instant lookbackStart, int batchSize);

    int countSyncedByConversionId(String conversionId, Long excludedId);

    int updateSyncOutcome(Long id,
                          SyncStatus syncStatus,
                          SyncErrorCode syncError,
                          SyncSkipReason syncSkipReason,
                          SyncFailReason syncFailReason,
                          String syncFailDetail,
                          Instant syncedAt,
                          Instant updatedAt);

    int updateClickMatch(ConversionRecord conversionRecord);

    int requeuePromotionNotConfigured(String channelUser, Instant lookbackStart, Instant updatedAt);

    int countPromotionNotConfigured(String channelUser, Instant lookbackStart);

    List<PromotionNotConfiguredAlert> findPromotionNotConfiguredAlerts(Instant lookbackStart);

    List<SyncFailAlert> findSyncFailAlerts(Instant lookbackStart);
}
