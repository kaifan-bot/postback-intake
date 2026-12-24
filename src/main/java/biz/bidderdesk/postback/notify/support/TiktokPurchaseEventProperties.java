package biz.bidderdesk.postback.notify.support;

import java.math.BigDecimal;

/**
 * TikTok Purchase 事件的 properties。
 * {@code value} 继续用佣金；其余字段有值才发送。
 */
public class TiktokPurchaseEventProperties {

    private final BigDecimal usdPayout;
    private final String orderId;
    private final String contentName;
    private final String contentCategory;
    private final String customerType;
    private final String shopId;

    public TiktokPurchaseEventProperties(BigDecimal usdPayout,
                                         String orderId,
                                         String contentName,
                                         String contentCategory,
                                         String customerType,
                                         String shopId) {
        this.usdPayout = usdPayout;
        this.orderId = orderId;
        this.contentName = contentName;
        this.contentCategory = contentCategory;
        this.customerType = customerType;
        this.shopId = shopId;
    }

    public BigDecimal getUsdPayout() {
        return usdPayout;
    }

    public String getOrderId() {
        return orderId;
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
