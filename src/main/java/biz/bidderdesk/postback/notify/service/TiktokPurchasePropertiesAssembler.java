package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.notify.support.TiktokPurchaseEventProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 把 Involve 转化字段组装成 TikTok Purchase properties。
 * 入库仍按 Involve 原文保存，解析只发生在发送时。
 */
@Component
public class TiktokPurchasePropertiesAssembler {

    public static final String CUSTOMER_TYPE_NEW = "new";
    public static final String CUSTOMER_TYPE_RETURNING = "returning";

    public TiktokPurchaseEventProperties assemble(InvolveConversion involveConversion) {
        if (involveConversion == null) {
            return new TiktokPurchaseEventProperties(null, null, null, null, null, null);
        }
        return new TiktokPurchaseEventProperties(
                involveConversion.getUsdPayout(),
                trimToNull(involveConversion.getOrderId()),
                trimToNull(involveConversion.getAdvertiserSub2()),
                trimToNull(involveConversion.getAdvertiserSub3()),
                resolveCustomerType(involveConversion.getAdvertiserSub4()),
                resolveShopId(involveConversion.getAdvertiserSub5()));
    }

    String resolveCustomerType(String advertiserSub4) {
        String firstSegment = firstSegment(advertiserSub4);
        if (firstSegment == null) {
            return null;
        }
        if ("NEW".equalsIgnoreCase(firstSegment)) {
            return CUSTOMER_TYPE_NEW;
        }
        if ("EXISTING".equalsIgnoreCase(firstSegment)) {
            return CUSTOMER_TYPE_RETURNING;
        }
        return null;
    }

    String resolveShopId(String advertiserSub5) {
        String firstSegment = firstSegment(advertiserSub5);
        if (firstSegment == null) {
            return null;
        }
        if (isDigitsOnly(firstSegment)) {
            return firstSegment;
        }
        return null;
    }

    private String firstSegment(String rawValue) {
        String trimmed = trimToNull(rawValue);
        if (trimmed == null) {
            return null;
        }
        int separatorIndex = trimmed.indexOf('|');
        if (separatorIndex < 0) {
            return trimmed;
        }
        return trimToNull(trimmed.substring(0, separatorIndex));
    }

    private boolean isDigitsOnly(String value) {
        for (int index = 0; index < value.length(); index++) {
            if (!Character.isDigit(value.charAt(index))) {
                return false;
            }
        }
        return true;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
