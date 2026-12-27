package biz.bidderdesk.postback.web.dto;

import java.time.Instant;

public class ChannelPromotionView {

    private Long id;
    private String channelUser;
    private String trafficType;
    private String status;
    private String landingUrlTemplate;
    private String affiliateSub2Meaning;
    private String affiliateSub3Meaning;
    private String affiliateSub4Meaning;
    private String offerId;
    private String finalAdvertiser;
    private String tiktokAdvertiserId;
    private String tiktokEventSourceId;
    private boolean tiktokAccessTokenConfigured;
    private String remark;
    private Instant createdAt;
    private Instant updatedAt;
    private String tiktokLandingUrl;
    private String hint;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChannelUser() {
        return channelUser;
    }

    public void setChannelUser(String channelUser) {
        this.channelUser = channelUser;
    }

    public String getTrafficType() {
        return trafficType;
    }

    public void setTrafficType(String trafficType) {
        this.trafficType = trafficType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLandingUrlTemplate() {
        return landingUrlTemplate;
    }

    public void setLandingUrlTemplate(String landingUrlTemplate) {
        this.landingUrlTemplate = landingUrlTemplate;
    }

    public String getAffiliateSub2Meaning() {
        return affiliateSub2Meaning;
    }

    public void setAffiliateSub2Meaning(String affiliateSub2Meaning) {
        this.affiliateSub2Meaning = affiliateSub2Meaning;
    }

    public String getAffiliateSub3Meaning() {
        return affiliateSub3Meaning;
    }

    public void setAffiliateSub3Meaning(String affiliateSub3Meaning) {
        this.affiliateSub3Meaning = affiliateSub3Meaning;
    }

    public String getAffiliateSub4Meaning() {
        return affiliateSub4Meaning;
    }

    public void setAffiliateSub4Meaning(String affiliateSub4Meaning) {
        this.affiliateSub4Meaning = affiliateSub4Meaning;
    }

    public String getOfferId() {
        return offerId;
    }

    public void setOfferId(String offerId) {
        this.offerId = offerId;
    }

    public String getFinalAdvertiser() {
        return finalAdvertiser;
    }

    public void setFinalAdvertiser(String finalAdvertiser) {
        this.finalAdvertiser = finalAdvertiser;
    }

    public String getTiktokAdvertiserId() {
        return tiktokAdvertiserId;
    }

    public void setTiktokAdvertiserId(String tiktokAdvertiserId) {
        this.tiktokAdvertiserId = tiktokAdvertiserId;
    }

    public String getTiktokEventSourceId() {
        return tiktokEventSourceId;
    }

    public void setTiktokEventSourceId(String tiktokEventSourceId) {
        this.tiktokEventSourceId = tiktokEventSourceId;
    }

    public boolean isTiktokAccessTokenConfigured() {
        return tiktokAccessTokenConfigured;
    }

    public void setTiktokAccessTokenConfigured(boolean tiktokAccessTokenConfigured) {
        this.tiktokAccessTokenConfigured = tiktokAccessTokenConfigured;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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

    public String getTiktokLandingUrl() {
        return tiktokLandingUrl;
    }

    public void setTiktokLandingUrl(String tiktokLandingUrl) {
        this.tiktokLandingUrl = tiktokLandingUrl;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }
}
