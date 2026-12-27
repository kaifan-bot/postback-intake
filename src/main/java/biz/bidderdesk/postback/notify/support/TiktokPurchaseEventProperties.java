package biz.bidderdesk.postback.notify.support;

import java.math.BigDecimal;

/**
 * TikTok Purchase 事件的 properties。
 * {@code value} 用当地佣金，{@code currency} 用 Involve 的 conversion_currency。
 * 其余字段有值才发送。
 */
public class TiktokPurchaseEventProperties {

    private final BigDecimal payout;
    private final String conversionCurrency;
    private final String orderId;
    private final String contentId;
    private final String contentName;
    private final String contentCategory;
    private final String customerType;
    private final String shopId;

    public TiktokPurchaseEventProperties(BigDecimal payout,
                                         String conversionCurrency,
                                         String orderId,
                                         String contentId,
                                         String contentName,
                                         String contentCategory,
                                         String customerType,
                                         String shopId) {
        this.payout = payout;
        this.conversionCurrency = conversionCurrency;
        this.orderId = orderId;
        this.contentId = contentId;
        this.contentName = contentName;
        this.contentCategory = contentCategory;
        this.customerType = customerType;
        this.shopId = shopId;
    }

    public BigDecimal getPayout() {
        return payout;
    }

    public String getConversionCurrency() {
        return conversionCurrency;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getContentId() {
        return contentId;
    }

    public String getContentName() {
        return contentName;
    }

    public String getContentCategory() {
        return contentCategory;
    }

    public String getCustomerType() {
        return customerType;
    }

    public String getShopId() {
        return shopId;
    }
}
