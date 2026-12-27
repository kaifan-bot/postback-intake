package biz.bidderdesk.postback.click.support;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URI;

/**
 * 校验并改写点击跳转使用的落地页地址。
 */
@Component
public class LandingUrlEditor {

    private static final Logger LOGGER = LoggerFactory.getLogger(LandingUrlEditor.class);

    public boolean isRedirectableLandingUrl(String landingUrl) {
        if (!StringUtils.hasText(landingUrl)) {
            LOGGER.error("landing url rejected reason=empty landingUrl={}", landingUrl);
            return false;
        }
        try {
            URI landingUri = new URI(toParseableUrl(landingUrl.trim()));
            String scheme = landingUri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                LOGGER.error("landing url rejected reason=invalid_scheme landingUrl={}", landingUrl);
                return false;
            }
            if (landingUri.getUserInfo() != null) {
                LOGGER.error("landing url rejected reason=user_info_present landingUrl={}", landingUrl);
                return false;
            }
            if (!StringUtils.hasText(landingUri.getHost())) {
                LOGGER.error("landing url rejected reason=missing_host landingUrl={}", landingUrl);
                return false;
            }
            return true;
        } catch (Exception exception) {
            LOGGER.error("landing url rejected reason=parse_failed landingUrl={}", landingUrl, exception);
            return false;
        }
    }

    public String replaceClickIdPlaceholder(String landingUrl, String clickIdPlaceholder, String clickId) {
        if (landingUrl == null) {
            return null;
        }
        String replacement = clickId == null ? "" : clickId;
        String placeholder = StringUtils.hasText(clickIdPlaceholder) ? clickIdPlaceholder : "{CLICK_ID}";
        return landingUrl.replace(placeholder, replacement);
    }

    private String toParseableUrl(String landingUrl) {
        return landingUrl.replace("{", "%7B").replace("}", "%7D");
    }
}
