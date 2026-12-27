package biz.bidderdesk.postback.click.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "postback.click")
public class TiktokClickProperties {

    private String clickIdPlaceholder = "{CLICK_ID}";

    public String getClickIdPlaceholder() {
        return clickIdPlaceholder;
    }

    public void setClickIdPlaceholder(String clickIdPlaceholder) {
        this.clickIdPlaceholder = clickIdPlaceholder;
    }
}
