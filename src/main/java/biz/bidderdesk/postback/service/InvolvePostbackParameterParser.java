package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * 把 Involve 查询宏映射到领域字段。
 * Involve 第一档槽位是 {@code aff_sub}/{@code adv_sub}（没有“1”）；也接受 aff_sub1/adv_sub1。
 * 时间宏按 Asia/Shanghai（UTC+8）墙钟时间解析。
 */
@Component
public class InvolvePostbackParameterParser {

    private static final DateTimeFormatter INVOLVE_DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final ZoneId INVOLVE_DATE_TIME_ZONE = ZoneId.of("Asia/Shanghai");

    public InvolveConversion parse(Map<String, String> queryParameters) throws InvolvePostbackParseException {
        String conversionId = requiredText(queryParameters, "conversion_id");
        String status = requiredText(queryParameters, "status");
        Instant datetimeConversion = requiredInstant(queryParameters, "datetime_conversion");
        BigDecimal payoutLocal = optionalDecimal(queryParameters, "payout_local");
        BigDecimal usdPayout = optionalDecimal(queryParameters, "usd_payout");
        if (payoutLocal == null && usdPayout == null) {
            throw new InvolvePostbackParseException("missing_or_blank:payout_local");
        }

        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setConversionId(conversionId);
        involveConversion.setStatus(status);
        involveConversion.setDatetimeConversion(datetimeConversion);
        involveConversion.setPayoutLocal(payoutLocal);
        involveConversion.setUsdPayout(usdPayout);

        involveConversion.setOrderId(optionalText(queryParameters, "order_id"));
        involveConversion.setOfferId(optionalText(queryParameters, "offer_id"));
        involveConversion.setOfferName(optionalText(queryParameters, "offer_name"));
        involveConversion.setDatetimeConversionUpdated(optionalInstant(queryParameters, "datetime_conversion_updated"));
        involveConversion.setSaleAmountLocal(optionalDecimal(queryParameters, "sale_amount_local"));
        involveConversion.setUsdSaleAmount(optionalDecimal(queryParameters, "usd_sale_amount"));
        involveConversion.setConversionCurrency(optionalText(queryParameters, "conversion_currency"));

        String channelUser = firstPresent(queryParameters, "aff_sub", "aff_sub1");
        involveConversion.setAffiliateSub1(channelUser);
        involveConversion.setChannelUser(channelUser);
        involveConversion.setPlatform("involve");
        involveConversion.setAffiliateSub2(optionalText(queryParameters, "aff_sub2"));
        involveConversion.setAffiliateSub3(optionalText(queryParameters, "aff_sub3"));
        involveConversion.setAffiliateSub4(optionalText(queryParameters, "aff_sub4"));

        involveConversion.setAdvertiserSub1(firstPresent(queryParameters, "adv_sub", "adv_sub1"));
        involveConversion.setAdvertiserSub2(optionalText(queryParameters, "adv_sub2"));
        involveConversion.setAdvertiserSub3(optionalText(queryParameters, "adv_sub3"));
        involveConversion.setAdvertiserSub4(optionalText(queryParameters, "adv_sub4"));
        involveConversion.setAdvertiserSub5(optionalText(queryParameters, "adv_sub5"));

        return involveConversion;
    }

    private String firstPresent(Map<String, String> queryParameters, String primaryName, String fallbackName) {
        String primary = optionalText(queryParameters, primaryName);
        if (primary != null) {
            return primary;
        }
        return optionalText(queryParameters, fallbackName);
    }

    private String requiredText(Map<String, String> queryParameters, String parameterName)
            throws InvolvePostbackParseException {
        String value = optionalText(queryParameters, parameterName);
        if (!StringUtils.hasText(value)) {
            throw new InvolvePostbackParseException("missing_or_blank:" + parameterName);
        }
        return value;
    }

    private String optionalText(Map<String, String> queryParameters, String parameterName) {
        String value = queryParameters.get(parameterName);
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private BigDecimal optionalDecimal(Map<String, String> queryParameters, String parameterName)
            throws InvolvePostbackParseException {
        String value = optionalText(queryParameters, parameterName);
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            throw new InvolvePostbackParseException("invalid_decimal:" + parameterName);
        }
    }

    private Instant requiredInstant(Map<String, String> queryParameters, String parameterName)
            throws InvolvePostbackParseException {
        Instant instant = optionalInstant(queryParameters, parameterName);
        if (instant == null) {
            throw new InvolvePostbackParseException("missing_or_invalid_datetime:" + parameterName);
        }
        return instant;
    }

    private Instant optionalInstant(Map<String, String> queryParameters, String parameterName)
            throws InvolvePostbackParseException {
        String value = optionalText(queryParameters, parameterName);
        if (value == null) {
            return null;
        }
        try {
            if (value.contains("T")) {
                return Instant.parse(value);
            }
            LocalDateTime localDateTime = LocalDateTime.parse(value, INVOLVE_DATE_TIME);
            return localDateTime.atZone(INVOLVE_DATE_TIME_ZONE).toInstant();
        } catch (DateTimeParseException exception) {
            throw new InvolvePostbackParseException("missing_or_invalid_datetime:" + parameterName);
        }
    }
}
