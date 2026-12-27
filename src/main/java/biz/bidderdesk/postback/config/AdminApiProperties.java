package biz.bidderdesk.postback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "postback.admin")
public class AdminApiProperties {

    /**
     * 运营接口访问令牌。为空时拒绝所有运营接口。
     */
    private String accessToken = "";

    /**
     * 生成 Involve PB 地址和 TikTok 落地页时使用的公网根地址。
     */
    private String publicBaseUrl = "https://track.bidderdesk.com";

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getPublicBaseUrl() {
        return publicBaseUrl;
    }

    public void setPublicBaseUrl(String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl;
    }
}
