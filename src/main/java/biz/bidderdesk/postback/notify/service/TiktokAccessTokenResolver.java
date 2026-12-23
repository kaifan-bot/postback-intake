package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TiktokAccessTokenResolver {

    private final TiktokNotifyProperties tiktokNotifyProperties;

    public TiktokAccessTokenResolver(TiktokNotifyProperties tiktokNotifyProperties) {
        this.tiktokNotifyProperties = tiktokNotifyProperties;
    }

    public String resolveAccessToken(String accessTokenReference) {
        String referenceKey = StringUtils.hasText(accessTokenReference) ? accessTokenReference.trim() : "default";
        String accessToken = tiktokNotifyProperties.getTiktok().getAccessTokens().get(referenceKey);
        if (!StringUtils.hasText(accessToken) && !"default".equals(referenceKey)) {
            accessToken = tiktokNotifyProperties.getTiktok().getAccessTokens().get("default");
        }
        return accessToken;
    }
}
