package biz.bidderdesk.postback.domain;

import java.time.Instant;

/**
 * 一次带 ttclid 的 TikTok 广告点击。
 * 没有 ttclid 的请求不入库。过期记录可按 clicked_at 删除。
 */
public class TiktokAdClick {

    private Long id;
    private String clickId;
    private String channelUser;
    private String tiktokClickId;
    private String clientIpAddress;
    private String userAgent;
    private Instant clickedAt;
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClickId() {
        return clickId;
    }

    public void setClickId(String clickId) {
        this.clickId = clickId;
    }

    public String getChannelUser() {
        return channelUser;
    }

    public void setChannelUser(String channelUser) {
        this.channelUser = channelUser;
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

    public Instant getClickedAt() {
        return clickedAt;
    }

    public void setClickedAt(Instant clickedAt) {
        this.clickedAt = clickedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
