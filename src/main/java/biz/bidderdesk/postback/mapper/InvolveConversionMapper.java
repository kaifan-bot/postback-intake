package biz.bidderdesk.postback.mapper;

import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.ConversionUsdPayoutSummary;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.PromotionNotConfiguredAlert;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncFailReason;
import biz.bidderdesk.postback.domain.SyncSkipReason;
import biz.bidderdesk.postback.domain.SyncStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;

@Mapper
public interface InvolveConversionMapper {

    InvolveConversion findById(@Param("id") Long id);

    InvolveConversion findByConversionId(@Param("conversionId") String conversionId);

    InvolveConversion findByConversionIdAndStatus(@Param("conversionId") String conversionId,
                                                  @Param("status") String status);

    int countSyncedByConversionId(@Param("conversionId") String conversionId,
                                  @Param("excludedId") Long excludedId);

    int insert(InvolveConversion involveConversion);

    List<InvolveConversion> findPendingForNotify(@Param("lookbackStart") Instant lookbackStart,
                                                 @Param("batchSize") int batchSize);

    List<InvolveConversion> findPositiveByOrderAndItem(@Param("orderId") String orderId,
                                                       @Param("advertiserSub2") String advertiserSub2,
                                                       @Param("excludedConversionId") String excludedConversionId);

    List<InvolveConversion> findNegativeByOrderAndItem(@Param("orderId") String orderId,
                                                       @Param("advertiserSub2") String advertiserSub2,
                                                       @Param("excludedConversionId") String excludedConversionId);

    int markReversed(@Param("id") Long id,
                     @Param("reversedByConversionId") String reversedByConversionId,
                     @Param("reversedAt") Instant reversedAt,
                     @Param("updatedAt") Instant updatedAt);

    int updateSyncOutcome(@Param("id") Long id,
                          @Param("syncStatus") SyncStatus syncStatus,
                          @Param("syncError") SyncErrorCode syncError,
                          @Param("syncSkipReason") SyncSkipReason syncSkipReason,
                          @Param("syncFailReason") SyncFailReason syncFailReason,
                          @Param("syncFailDetail") String syncFailDetail,
                          @Param("syncedAt") Instant syncedAt,
                          @Param("updatedAt") Instant updatedAt);

    int updateClickMatch(ConversionRecord conversionRecord);

    int requeuePromotionNotConfigured(@Param("channelUser") String channelUser,
                                      @Param("lookbackStart") Instant lookbackStart,
                                      @Param("updatedAt") Instant updatedAt);

    int countPromotionNotConfigured(@Param("channelUser") String channelUser,
                                    @Param("lookbackStart") Instant lookbackStart);

    List<PromotionNotConfiguredAlert> findPromotionNotConfiguredAlerts(
            @Param("lookbackStart") Instant lookbackStart);

    List<InvolveConversion> searchConversions(@Param("conversionId") String conversionId,
                                              @Param("orderId") String orderId,
                                              @Param("offerName") String offerName,
                                              @Param("offerId") String offerId,
                                              @Param("channelUser") String channelUser,
                                              @Param("involveStatus") String involveStatus,
                                              @Param("syncStatus") String syncStatus,
                                              @Param("clickMatchStatus") String clickMatchStatus,
                                              @Param("syncSkipReason") String syncSkipReason,
                                              @Param("syncFailReason") String syncFailReason,
                                              @Param("conversionStart") Instant conversionStart,
                                              @Param("conversionEnd") Instant conversionEnd,
                                              @Param("offset") int offset,
                                              @Param("pageSize") int pageSize);

    ConversionUsdPayoutSummary sumUsdPayout(@Param("conversionId") String conversionId,
                                            @Param("orderId") String orderId,
                                            @Param("offerName") String offerName,
                                            @Param("offerId") String offerId,
                                            @Param("channelUser") String channelUser,
                                            @Param("involveStatus") String involveStatus,
                                            @Param("syncStatus") String syncStatus,
                                            @Param("clickMatchStatus") String clickMatchStatus,
                                            @Param("syncSkipReason") String syncSkipReason,
                                            @Param("syncFailReason") String syncFailReason,
                                            @Param("conversionStart") Instant conversionStart,
                                            @Param("conversionEnd") Instant conversionEnd);

    int countConversions(@Param("conversionId") String conversionId,
                         @Param("orderId") String orderId,
                         @Param("offerName") String offerName,
                         @Param("offerId") String offerId,
                         @Param("channelUser") String channelUser,
                         @Param("involveStatus") String involveStatus,
                         @Param("syncStatus") String syncStatus,
                         @Param("clickMatchStatus") String clickMatchStatus,
                         @Param("syncSkipReason") String syncSkipReason,
                         @Param("syncFailReason") String syncFailReason,
                         @Param("conversionStart") Instant conversionStart,
                         @Param("conversionEnd") Instant conversionEnd);

    List<biz.bidderdesk.postback.domain.SyncFailAlert> findSyncFailAlerts(
            @Param("lookbackStart") Instant lookbackStart);
}
