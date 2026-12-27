package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 识别 Shein 转化，并判断金额是不是负数冲正。
 */
@Component
public class SheinOfferResolver {

    private final TiktokNotifyProperties tiktokNotifyProperties;

    public SheinOfferResolver(TiktokNotifyProperties tiktokNotifyProperties) {
        this.tiktokNotifyProperties = tiktokNotifyProperties;
    }

    public boolean isSheinOffer(ConversionRecord conversionRecord) {
        if (conversionRecord == null) {
            return false;
        }
        if (matchesConfiguredOfferId(conversionRecord.getOfferId())) {
            return true;
        }
        return containsKeyword(conversionRecord.getOfferName(), tiktokNotifyProperties.getSheinOfferNameKeyword());
    }

    public boolean isNegativeAmount(ConversionRecord conversionRecord) {
        if (conversionRecord == null) {
            return false;
        }
        return isNegative(conversionRecord.resolveSaleAmount()) || isNegative(conversionRecord.resolveCommissionAmount());
    }

    private boolean matchesConfiguredOfferId(String offerId) {
        if (!StringUtils.hasText(offerId)) {
            return false;
        }
        List<String> configuredOfferIds = tiktokNotifyProperties.getSheinOfferIds();
        if (configuredOfferIds == null || configuredOfferIds.isEmpty()) {
            return false;
        }
        String trimmedOfferId = offerId.trim();
        for (String configuredOfferId : configuredOfferIds) {
            if (trimmedOfferId.equals(configuredOfferId)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsKeyword(String offerName, String keyword) {
        if (!StringUtils.hasText(offerName) || !StringUtils.hasText(keyword)) {
            return false;
        }
        return offerName.toLowerCase().contains(keyword.trim().toLowerCase());
    }

    private boolean isNegative(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) < 0;
    }
}
