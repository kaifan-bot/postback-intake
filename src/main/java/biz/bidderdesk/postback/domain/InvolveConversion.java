package biz.bidderdesk.postback.domain;

import java.math.BigDecimal;
import java.time.Instant;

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
    private SyncStatus syncStatus;
    private Instant syncedAt;
    private String syncError;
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

    public String getSyncError() {
        return syncError;
    }

    public void setSyncError(String syncError) {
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
