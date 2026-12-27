package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.notify.support.TiktokPurchaseEventProperties;
import biz.bidderdesk.postback.service.ChannelPromotionLinkService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 把 Involve 转化字段组装成 TikTok Purchase properties。
 * 入库仍按 Involve 原文保存，解析只发生在发送时。
 * 不同广告主的 adv_sub 含义不同，按推广上的最终广告主选择策略。
 */
@Component
public class TiktokPurchasePropertiesAssembler {

    public static final String CUSTOMER_TYPE_NEW = "new";
    public static final String CUSTOMER_TYPE_RETURNING = "returning";

    public TiktokPurchaseEventProperties assemble(ConversionRecord conversionRecord, String finalAdvertiser) {
        if (conversionRecord == null) {
            return emptyProperties();
        }
        if (!(conversionRecord instanceof InvolveConversion)) {
            return assembleCommon(conversionRecord);
        }
        InvolveConversion involveConversion = (InvolveConversion) conversionRecord;
        if (ChannelPromotionLinkService.FINAL_ADVERTISER_SHEIN.equals(finalAdvertiser)) {
            return assembleShein(involveConversion);
        }
        if (ChannelPromotionLinkService.FINAL_ADVERTISER_TIKTOK_SHOP.equals(finalAdvertiser)) {
            return assembleTiktokShop(involveConversion);
        }
        return assembleShopee(involveConversion);
    }

    private TiktokPurchaseEventProperties assembleCommon(ConversionRecord conversionRecord) {
        return new TiktokPurchaseEventProperties(
                conversionRecord.getPayoutLocal(),
                normalizeCurrency(conversionRecord.getConversionCurrency()),
                trimToNull(conversionRecord.getOrderId()),
                null,
                null,
                null,
                null,
                null);
    }

    private TiktokPurchaseEventProperties assembleShopee(InvolveConversion involveConversion) {
        return new TiktokPurchaseEventProperties(
                involveConversion.getPayoutLocal(),
                normalizeCurrency(involveConversion.getConversionCurrency()),
                trimToNull(involveConversion.getOrderId()),
                null,
                trimToNull(involveConversion.getAdvertiserSub2()),
                trimToNull(involveConversion.getAdvertiserSub3()),
                resolveCustomerType(involveConversion.getAdvertiserSub4()),
                resolveShopId(involveConversion.getAdvertiserSub5()));
    }

    private TiktokPurchaseEventProperties assembleShein(InvolveConversion involveConversion) {
        return new TiktokPurchaseEventProperties(
                involveConversion.getPayoutLocal(),
                normalizeCurrency(involveConversion.getConversionCurrency()),
                trimToNull(involveConversion.getOrderId()),
                digitsOnlyOrNull(involveConversion.getAdvertiserSub2()),
                trimToNull(involveConversion.getAdvertiserSub3()),
                null,
                null,
                null);
    }

    private TiktokPurchaseEventProperties assembleTiktokShop(InvolveConversion involveConversion) {
        String skuId = trimToNull(involveConversion.getAdvertiserSub2());
        String productId = trimToNull(involveConversion.getAdvertiserSub4());
        return new TiktokPurchaseEventProperties(
                involveConversion.getPayoutLocal(),
                normalizeCurrency(involveConversion.getConversionCurrency()),
                trimToNull(involveConversion.getOrderId()),
                skuId != null ? skuId : productId,
                trimToNull(involveConversion.getAdvertiserSub3()),
                null,
                null,
                null);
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

    private TiktokPurchaseEventProperties emptyProperties() {
        return new TiktokPurchaseEventProperties(null, null, null, null, null, null, null, null);
    }

    private String digitsOnlyOrNull(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null || !isDigitsOnly(trimmed)) {
            return null;
        }
        return trimmed;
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

    private String normalizeCurrency(String conversionCurrency) {
        String trimmed = trimToNull(conversionCurrency);
        if (trimmed == null) {
            return null;
        }
        return trimmed.toUpperCase();
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
