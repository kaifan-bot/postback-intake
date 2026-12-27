package biz.bidderdesk.postback.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 各联盟平台转化记录的公共字段。
 * 入库、点击匹配和 TikTok 通知都按这些字段处理；平台原始槽位留在子类。
 */
public class ConversionRecord {

    private Long id;
    private String platform;
    private Long apiClientId;
    private String requestId;
    /**
     * 我们自己生成的事件 ID。同一 conversion_id 的不同状态各有一条，回传时作为 TikTok event_id。
     */
    private String eventId;
    private String conversionId;
    private String orderId;
    private String offerId;
    private String offerName;
    private Instant datetimeConversion;
    private Instant datetimeConversionUpdated;

    /**
     * 平台原始转化状态文本。只由入库写入，不是 TikTok 同步结果。
     */
    private String status;

    private BigDecimal usdPayout;
    private BigDecimal usdSaleAmount;
    private BigDecimal payoutLocal;
    private BigDecimal saleAmountLocal;
    private String conversionCurrency;

    /**
     * 推广主键。Involve 入库时从 aff_sub 写入。
     */
    private String channelUser;

    /**
     * 落地页带回的我们自己的点击 ID。PB 入库匹配点击后写入。
     */
    private String clickId;

    /**
     * {@link #clickMatchStatus} 为 matched 时，从 {@code tiktok_ad_click} 复制过来的 TikTok 点击 ID。
     */
    private String tiktokClickId;
    private String clientIpAddress;
    private String userAgent;
    private ClickMatchStatus clickMatchStatus;

    /**
     * 下游通知队列状态。入库可先写 pending 或 skipped；通知后再写 synced 或 failed。
     */
    private SyncStatus syncStatus;
    private Instant syncedAt;
    private SyncErrorCode syncError;
    private SyncSkipReason syncSkipReason;
    private SyncFailReason syncFailReason;
    private String syncFailDetail;
    private Instant createdAt;
    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public Long getApiClientId() {
        return apiClientId;
    }

    public void setApiClientId(Long apiClientId) {
        this.apiClientId = apiClientId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getConversionId() {
        return conversionId;
    }

    public void setConversionId(String conversionId) {
        this.conversionId = conversionId;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOfferId() {
        return offerId;
    }

    public void setOfferId(String offerId) {
        this.offerId = offerId;
    }

    public String getOfferName() {
        return offerName;
    }

    public void setOfferName(String offerName) {
        this.offerName = offerName;
    }

    public Instant getDatetimeConversion() {
        return datetimeConversion;
    }

    public void setDatetimeConversion(Instant datetimeConversion) {
        this.datetimeConversion = datetimeConversion;
    }

    public Instant getDatetimeConversionUpdated() {
        return datetimeConversionUpdated;
    }

    public void setDatetimeConversionUpdated(Instant datetimeConversionUpdated) {
        this.datetimeConversionUpdated = datetimeConversionUpdated;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getUsdPayout() {
        return usdPayout;
    }

    public void setUsdPayout(BigDecimal usdPayout) {
        this.usdPayout = usdPayout;
    }

    public BigDecimal getUsdSaleAmount() {
        return usdSaleAmount;
    }

    public void setUsdSaleAmount(BigDecimal usdSaleAmount) {
        this.usdSaleAmount = usdSaleAmount;
    }

    public BigDecimal getPayoutLocal() {
        return payoutLocal;
    }

    public void setPayoutLocal(BigDecimal payoutLocal) {
        this.payoutLocal = payoutLocal;
    }

    public BigDecimal getSaleAmountLocal() {
        return saleAmountLocal;
    }

    public void setSaleAmountLocal(BigDecimal saleAmountLocal) {
        this.saleAmountLocal = saleAmountLocal;
    }

    public String getConversionCurrency() {
        return conversionCurrency;
    }

    public void setConversionCurrency(String conversionCurrency) {
        this.conversionCurrency = conversionCurrency;
    }

    public BigDecimal resolveCommissionAmount() {
        return payoutLocal != null ? payoutLocal : usdPayout;
    }

    public BigDecimal resolveSaleAmount() {
        return saleAmountLocal != null ? saleAmountLocal : usdSaleAmount;
    }

    public String resolveConversionCurrency() {
        if (conversionCurrency != null && !conversionCurrency.trim().isEmpty()) {
            return conversionCurrency.trim();
        }
        if (payoutLocal == null && usdPayout != null) {
            return "USD";
        }
        return null;
    }

    public String getChannelUser() {
        return channelUser;
    }

    public void setChannelUser(String channelUser) {
        this.channelUser = channelUser;
    }

    public String getClickId() {
        return clickId;
    }

    public void setClickId(String clickId) {
        this.clickId = clickId;
    }

    public String getTiktokClickId() {
        return tiktokClickId;
    }

    public void setTiktokClickId(String tiktokClickId) {
        this.tiktokClickId = tiktokClickId;
    }

    public String getClientIpAddress() {
        return clientIpAddress;
    }

    public void setClientIpAddress(String clientIpAddress) {
        this.clientIpAddress = clientIpAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public ClickMatchStatus getClickMatchStatus() {
        return clickMatchStatus;
    }

    public void setClickMatchStatus(ClickMatchStatus clickMatchStatus) {
        this.clickMatchStatus = clickMatchStatus;
    }

    public SyncStatus getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(SyncStatus syncStatus) {
        this.syncStatus = syncStatus;
    }

    public Instant getSyncedAt() {
        return syncedAt;
    }

    public void setSyncedAt(Instant syncedAt) {
        this.syncedAt = syncedAt;
    }

    public SyncErrorCode getSyncError() {
        return syncError;
    }

    public void setSyncError(SyncErrorCode syncError) {
        this.syncError = syncError;
    }

    public SyncSkipReason getSyncSkipReason() {
        return syncSkipReason;
    }

    public void setSyncSkipReason(SyncSkipReason syncSkipReason) {
        this.syncSkipReason = syncSkipReason;
    }

    public SyncFailReason getSyncFailReason() {
        return syncFailReason;
    }

    public void setSyncFailReason(SyncFailReason syncFailReason) {
        this.syncFailReason = syncFailReason;
    }

    public String getSyncFailDetail() {
        return syncFailDetail;
    }

    public void setSyncFailDetail(String syncFailDetail) {
        this.syncFailDetail = syncFailDetail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
