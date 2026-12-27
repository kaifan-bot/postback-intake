package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.click.service.TiktokClickMatchService;
import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncSkipReason;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class InvolvePostbackIngestService implements PostbackIngestService {

    public static final String PLATFORM = "involve";

    private static final Logger LOGGER = LoggerFactory.getLogger(InvolvePostbackIngestService.class);

    private final InvolvePostbackParameterParser involvePostbackParameterParser;
    private final InvolveConversionStatusResolver involveConversionStatusResolver;
    private final InvolveConversionMapper involveConversionMapper;
    private final TiktokClickMatchService tiktokClickMatchService;
    private final SheinConversionReversalService sheinConversionReversalService;

    public InvolvePostbackIngestService(InvolvePostbackParameterParser involvePostbackParameterParser,
                                        InvolveConversionStatusResolver involveConversionStatusResolver,
                                        InvolveConversionMapper involveConversionMapper,
                                        TiktokClickMatchService tiktokClickMatchService,
                                        SheinConversionReversalService sheinConversionReversalService) {
        this.involvePostbackParameterParser = involvePostbackParameterParser;
        this.involveConversionStatusResolver = involveConversionStatusResolver;
        this.involveConversionMapper = involveConversionMapper;
        this.tiktokClickMatchService = tiktokClickMatchService;
        this.sheinConversionReversalService = sheinConversionReversalService;
    }

    @Override
    public String platform() {
        return PLATFORM;
    }

    @Override
    public String channel() {
        return ApiClientAdminService.CHANNEL_INVOLVE_POSTBACK;
    }

    @Override
    @Transactional
    public PostbackIngestResult ingest(ApiClient apiClient,
                                       String requestId,
                                       Map<String, String> queryParameters) throws PostbackParseException {
        InvolveConversion involveConversion = ingestInvolve(apiClient, requestId, queryParameters);
        return new PostbackIngestResult(involveConversion.getConversionId());
    }

    @Transactional
    public InvolveConversion ingestInvolve(ApiClient apiClient,
                                           String requestId,
                                           Map<String, String> queryParameters) throws InvolvePostbackParseException {
        InvolveConversion parsed = involvePostbackParameterParser.parse(queryParameters);
        Instant now = Instant.now();

        InvolveConversion existing = involveConversionMapper.findByConversionIdAndStatus(
                parsed.getConversionId(), parsed.getStatus());
        if (existing != null) {
            LOGGER.info("duplicate involve conversion conversionId={} status={} eventId={}",
                    existing.getConversionId(), existing.getStatus(), existing.getEventId());
            return existing;
        }

        SyncStatus resolvedSyncStatus = involveConversionStatusResolver.resolveSyncStatus(parsed.getStatus());
        SyncErrorCode resolvedSyncError = involveConversionStatusResolver.resolveSyncError(parsed.getStatus());

        parsed.setPlatform(PLATFORM);
        parsed.setApiClientId(apiClient.getId());
        parsed.setRequestId(requestId);
        parsed.setEventId(UUID.randomUUID().toString());
        parsed.setSyncStatus(resolvedSyncStatus);
        parsed.setSyncError(resolvedSyncError);
        parsed.setSyncSkipReason(resolvedSyncStatus == SyncStatus.skipped
                ? SyncSkipReason.status_not_eligible
                : null);
        parsed.setSyncFailReason(null);
        parsed.setSyncFailDetail(null);
        parsed.setCreatedAt(now);
        parsed.setUpdatedAt(now);
        tiktokClickMatchService.matchPostbackClick(parsed);
        try {
            involveConversionMapper.insert(parsed);
        } catch (DataIntegrityViolationException duplicateException) {
            InvolveConversion duplicated = involveConversionMapper.findByConversionIdAndStatus(
                    parsed.getConversionId(), parsed.getStatus());
            if (duplicated != null) {
                LOGGER.info("duplicate involve conversion after insert conversionId={} status={} eventId={}",
                        duplicated.getConversionId(), duplicated.getStatus(), duplicated.getEventId());
                return duplicated;
            }
            throw duplicateException;
        }
        sheinConversionReversalService.applyAfterIngest(parsed, now);
        LOGGER.info("inserted involve conversion conversionId={} status={} eventId={} syncStatus={} clickMatchStatus={}",
                parsed.getConversionId(), parsed.getStatus(), parsed.getEventId(),
                parsed.getSyncStatus(), parsed.getClickMatchStatus());
        return parsed;
    }
}
