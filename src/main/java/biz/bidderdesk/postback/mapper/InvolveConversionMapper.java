package biz.bidderdesk.postback.mapper;

import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;

@Mapper
public interface InvolveConversionMapper {

    InvolveConversion findByConversionId(@Param("conversionId") String conversionId);

    int insert(InvolveConversion involveConversion);

    int updateByConversionId(InvolveConversion involveConversion);

    List<InvolveConversion> findPendingForNotify(@Param("lookbackStart") Instant lookbackStart,
                                                 @Param("batchSize") int batchSize);

    int updateSyncOutcome(@Param("id") Long id,
                          @Param("syncStatus") SyncStatus syncStatus,
                          @Param("syncError") SyncErrorCode syncError,
                          @Param("syncedAt") Instant syncedAt,
                          @Param("updatedAt") Instant updatedAt);
}
