package biz.bidderdesk.postback.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Involve 回传转化记录。
 * <p>
 * 大部分字段由业务 A（PB 入库）按 Involve 宏 1:1 写入。
 * {@link #syncStatus}、{@link #syncedAt}、{@link #syncError} 在 TikTok（或其他渠道）通知后由业务 B 负责；
 * 入库时可以先给 {@link #syncStatus}/{@link #syncError} 写初始的 {@code pending}/{@code skipped}。
 */
public class InvolveConversion {

    private Long id;
    private Long apiClientId;
    private String requestId;
    private String conversionId;
    private String orderId;
    private String offerId;
    private String offerName;
    private Instant datetimeConversion;
    private Instant datetimeConversionUpdated;

    /**
     * Involve 原始转化状态文本（如 Approved / Paid / Rejected）。
     * 只由业务 A 入库写入，不是 TikTok 同步结果。
     */
    private String status;

    private BigDecimal usdPayout;
    private BigDecimal usdSaleAmount;
    private String affiliateSub1;
    private String affiliateSub2;
    private String affiliateSub3;
    private String affiliateSub4;
    private String advertiserSub1;
    private String advertiserSub2;
    private String advertiserSub3;
    private String advertiserSub4;
    private String advertiserSub5;
    private String offerStatus;

    /**
     * Involve 从落地页 meaning 为 {@code click_id} 的槽位带回的我们自己的点击 ID。
     * PB 入库匹配点击后写入，不是 Involve 宏。
     */
    private String clickId;

    /**
     * {@link #clickMatchStatus} 为 matched 时，从 {@code tiktok_ad_click} 复制过来的 TikTok 点击 ID。
     */
    private String tiktokClickId;

    /**
     * TikTok 广告点击时采集的用户 IP。PB 入库时复制过来。
     */
    private String clientIpAddress;

    /**
     * TikTok 广告点击时采集的 User-Agent。PB 入库时复制过来。
     */
    private String userAgent;

    /**
     * 这条 PB 与 {@code tiktok_ad_click} 的匹配结果。
     * 匹配失败时标明卡在哪一步。
     */
    private ClickMatchStatus clickMatchStatus;

    /**
     * 业务 B 下游通知队列状态（TikTok EAPI 同步）。
     * 入库可先写 {@code pending} 或 {@code skipped}；业务 B 通知后再写 {@code synced} 或 {@code failed}。
     */
    private SyncStatus syncStatus;

    /**
     * 业务 B 成功通知下游渠道的时间。成功前为空。
     * 只由业务 B 写入。
     */
    private Instant syncedAt;

    /**
     * 下游同步结果码（不是 Involve 状态文本）。
     * {@link SyncStatus#pending} 期间为 {@code null}；入库跳过时写 {@link SyncErrorCode#not_required}；
     * 业务 B 成功写 {@link SyncErrorCode#none}，通知失败写 {@link SyncErrorCode#failed}。
     */
    private SyncErrorCode syncError;

    private Instant createdAt;
    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getAffiliateSub1() {
        return affiliateSub1;
    }

    public void setAffiliateSub1(String affiliateSub1) {
        this.affiliateSub1 = affiliateSub1;
    }

    public String getAffiliateSub2() {
        return affiliateSub2;
    }

    public void setAffiliateSub2(String affiliateSub2) {
        this.affiliateSub2 = affiliateSub2;
    }

    public String getAffiliateSub3() {
        return affiliateSub3;
    }

    public void setAffiliateSub3(String affiliateSub3) {
        this.affiliateSub3 = affiliateSub3;
    }

    public String getAffiliateSub4() {
        return affiliateSub4;
    }

    public void setAffiliateSub4(String affiliateSub4) {
        this.affiliateSub4 = affiliateSub4;
    }

    public String getAdvertiserSub1() {
        return advertiserSub1;
    }

    public void setAdvertiserSub1(String advertiserSub1) {
        this.advertiserSub1 = advertiserSub1;
    }

    public String getAdvertiserSub2() {
        return advertiserSub2;
    }

    public void setAdvertiserSub2(String advertiserSub2) {
        this.advertiserSub2 = advertiserSub2;
    }

    public String getAdvertiserSub3() {
        return advertiserSub3;
    }

    public void setAdvertiserSub3(String advertiserSub3) {
        this.advertiserSub3 = advertiserSub3;
    }

    public String getAdvertiserSub4() {
        return advertiserSub4;
    }

    public void setAdvertiserSub4(String advertiserSub4) {
        this.advertiserSub4 = advertiserSub4;
    }

    public String getAdvertiserSub5() {
        return advertiserSub5;
    }

    public void setAdvertiserSub5(String advertiserSub5) {
        this.advertiserSub5 = advertiserSub5;
    }

    public String getOfferStatus() {
        return offerStatus;
    }

    public void setOfferStatus(String offerStatus) {
        this.offerStatus = offerStatus;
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
