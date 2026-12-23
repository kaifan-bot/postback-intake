package biz.bidderdesk.postback.click.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ConfigurationProperties(prefix = "postback.click")
public class TiktokClickProperties {

    private String clickIdPlaceholder = "{CLICK_ID}";
    private List<String> allowedLandingHostSuffixes = new ArrayList<String>(Arrays.asList(
            "invl.me", "invol.co", "involve.asia"));

    public String getClickIdPlaceholder() {
        return clickIdPlaceholder;
    }

    public void setClickIdPlaceholder(String clickIdPlaceholder) {
        this.clickIdPlaceholder = clickIdPlaceholder;
    }

    public List<String> getAllowedLandingHostSuffixes() {
        return allowedLandingHostSuffixes;
    }

    public void setAllowedLandingHostSuffixes(List<String> allowedLandingHostSuffixes) {
        this.allowedLandingHostSuffixes = allowedLandingHostSuffixes;
    }
}
