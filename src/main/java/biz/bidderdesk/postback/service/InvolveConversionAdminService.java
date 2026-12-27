package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import biz.bidderdesk.postback.web.dto.ConversionPageResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;

@Service
public class InvolveConversionAdminService {

    private static final ZoneId DISPLAY_ZONE = ZoneId.of("Asia/Shanghai");
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAXIMUM_PAGE_SIZE = 100;

    private final InvolveConversionMapper involveConversionMapper;

    public InvolveConversionAdminService(InvolveConversionMapper involveConversionMapper) {
        this.involveConversionMapper = involveConversionMapper;
    }

    public ConversionPageResponse search(String conversionId,
                                         String orderId,
                                         String offerName,
                                         String channelUser,
                                         String involveStatus,
                                         String syncStatus,
                                         String clickMatchStatus,
                                         String syncSkipReason,
                                         String syncFailReason,
                                         String conversionStartDate,
                                         String conversionEndDate,
                                         Integer pageNumber,
                                         Integer pageSize) {
        int resolvedPageNumber = pageNumber == null || pageNumber < 1 ? 1 : pageNumber;
        int resolvedPageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAXIMUM_PAGE_SIZE);
        Instant conversionStart = startOfDay(conversionStartDate);
        Instant conversionEnd = endOfDay(conversionEndDate);
        int offset = (resolvedPageNumber - 1) * resolvedPageSize;

        int totalCount = involveConversionMapper.countConversions(
                trimToNull(conversionId), trimToNull(orderId), trimToNull(offerName), trimToNull(channelUser),
                trimToNull(involveStatus), trimToNull(syncStatus), trimToNull(clickMatchStatus),
                trimToNull(syncSkipReason), trimToNull(syncFailReason), conversionStart, conversionEnd);
        List<InvolveConversion> conversions = involveConversionMapper.searchConversions(
                trimToNull(conversionId), trimToNull(orderId), trimToNull(offerName), trimToNull(channelUser),
                trimToNull(involveStatus), trimToNull(syncStatus), trimToNull(clickMatchStatus),
                trimToNull(syncSkipReason), trimToNull(syncFailReason), conversionStart, conversionEnd,
                offset, resolvedPageSize);

        ConversionPageResponse response = new ConversionPageResponse();
        response.setTotalCount(totalCount);
        response.setPageNumber(resolvedPageNumber);
        response.setPageSize(resolvedPageSize);
        response.setConversions(conversions == null ? Collections.<InvolveConversion>emptyList() : conversions);
        return response;
    }

    public InvolveConversion findByConversionId(String conversionId) {
        if (!StringUtils.hasText(conversionId)) {
            throw new IllegalArgumentException("conversion_id 不能为空");
        }
        InvolveConversion involveConversion = involveConversionMapper.findByConversionId(conversionId.trim());
        if (involveConversion == null) {
            throw new IllegalArgumentException("找不到这笔 PB");
        }
        return involveConversion;
    }

    public InvolveConversion findById(Long conversionRowId) {
        if (conversionRowId == null) {
            throw new IllegalArgumentException("记录 ID 不能为空");
        }
        InvolveConversion involveConversion = involveConversionMapper.findById(conversionRowId);
        if (involveConversion == null) {
            throw new IllegalArgumentException("找不到这笔 PB");
        }
        return involveConversion;
    }

    private Instant startOfDay(String dateText) {
        if (!StringUtils.hasText(dateText)) {
            return null;
        }
        return LocalDate.parse(dateText.trim()).atStartOfDay(DISPLAY_ZONE).toInstant();
    }

    private Instant endOfDay(String dateText) {
        if (!StringUtils.hasText(dateText)) {
            return null;
        }
        return LocalDate.parse(dateText.trim()).plusDays(1).atStartOfDay(DISPLAY_ZONE).minusNanos(1).toInstant();
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
