package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Maps Involve query macros 1:1 into domain fields.
 * Query parameter names stay Involve protocol names (aff_sub1, etc.);
 * Java fields use full semantic names.
 */
@Component
public class InvolvePostbackParameterParser {

    private static final DateTimeFormatter INVOLVE_DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public InvolveConversion parse(Map<String, String> queryParameters) throws InvolvePostbackParseException {
        String conversionId = requiredText(queryParameters, "conversion_id");
        String status = requiredText(queryParameters, "status");
        Instant datetimeConversion = requiredInstant(queryParameters, "datetime_conversion");
        BigDecimal usdPayout = requiredDecimal(queryParameters, "usd_payout");

        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setConversionId(conversionId);
        involveConversion.setStatus(status);
        involveConversion.setDatetimeConversion(datetimeConversion);
        involveConversion.setUsdPayout(usdPayout);

        involveConversion.setOrderId(optionalText(queryParameters, "order_id"));
        involveConversion.setOfferId(optionalText(queryParameters, "offer_id"));
        involveConversion.setOfferName(optionalText(queryParameters, "offer_name"));
        involveConversion.setDatetimeConversionUpdated(optionalInstant(queryParameters, "datetime_conversion_updated"));
        involveConversion.setUsdSaleAmount(optionalDecimal(queryParameters, "usd_sale_amount"));

        involveConversion.setAffiliateSub1(optionalText(queryParameters, "aff_sub1"));
        involveConversion.setAffiliateSub2(optionalText(queryParameters, "aff_sub2"));
        involveConversion.setAffiliateSub3(optionalText(queryParameters, "aff_sub3"));
        involveConversion.setAffiliateSub4(optionalText(queryParameters, "aff_sub4"));

        involveConversion.setAdvertiserSub1(optionalText(queryParameters, "adv_sub1"));
        involveConversion.setAdvertiserSub2(optionalText(queryParameters, "adv_sub2"));
        involveConversion.setAdvertiserSub3(optionalText(queryParameters, "adv_sub3"));
        involveConversion.setAdvertiserSub4(optionalText(queryParameters, "adv_sub4"));
        involveConversion.setAdvertiserSub5(optionalText(queryParameters, "adv_sub5"));
        involveConversion.setOfferStatus(optionalText(queryParameters, "offer_status"));

        return involveConversion;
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

    private BigDecimal requiredDecimal(Map<String, String> queryParameters, String parameterName)
            throws InvolvePostbackParseException {
        String value = requiredText(queryParameters, parameterName);
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            throw new InvolvePostbackParseException("invalid_decimal:" + parameterName);
        }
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
            return localDateTime.toInstant(ZoneOffset.UTC);
        } catch (DateTimeParseException exception) {
            throw new InvolvePostbackParseException("missing_or_invalid_datetime:" + parameterName);
        }
    }
}
