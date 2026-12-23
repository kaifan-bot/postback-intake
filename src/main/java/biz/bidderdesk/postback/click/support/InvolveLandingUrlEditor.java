package biz.bidderdesk.postback.click.support;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLDecoder;
import java.util.List;

/**
 * 读取并改写 TikTok 点击跳转使用的 Involve 落地页地址。
 */
@Component
public class InvolveLandingUrlEditor {

    public boolean isAllowedLandingUrl(String landingUrl, List<String> allowedHostSuffixes) {
        if (!StringUtils.hasText(landingUrl) || allowedHostSuffixes == null || allowedHostSuffixes.isEmpty()) {
            return false;
        }
        try {
            URI landingUri = new URI(toParseableUrl(landingUrl.trim()));
            String scheme = landingUri.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                return false;
            }
            if (landingUri.getUserInfo() != null) {
                return false;
            }
            String host = landingUri.getHost();
            if (!StringUtils.hasText(host)) {
                return false;
            }
            String normalizedHost = host.toLowerCase();
            for (String allowedHostSuffix : allowedHostSuffixes) {
                if (!StringUtils.hasText(allowedHostSuffix)) {
                    continue;
                }
                String normalizedSuffix = allowedHostSuffix.trim().toLowerCase();
                if (normalizedSuffix.startsWith(".")) {
                    normalizedSuffix = normalizedSuffix.substring(1);
                }
                if (normalizedHost.equals(normalizedSuffix)
                        || normalizedHost.endsWith("." + normalizedSuffix)) {
                    return true;
                }
            }
            return false;
        } catch (Exception exception) {
            return false;
        }
    }

    public String readAffiliateSub(String landingUrl) {
        String affiliateSub = readQueryParameter(landingUrl, "aff_sub");
        if (StringUtils.hasText(affiliateSub)) {
            return affiliateSub.trim();
        }
        String affiliateSub1 = readQueryParameter(landingUrl, "aff_sub1");
        return StringUtils.hasText(affiliateSub1) ? affiliateSub1.trim() : null;
    }

    public String replaceClickIdPlaceholder(String landingUrl, String clickIdPlaceholder, String clickId) {
        if (landingUrl == null) {
            return null;
        }
        String replacement = clickId == null ? "" : clickId;
        String placeholder = StringUtils.hasText(clickIdPlaceholder) ? clickIdPlaceholder : "{CLICK_ID}";
        return landingUrl.replace(placeholder, replacement);
    }

    private String readQueryParameter(String landingUrl, String parameterName) {
        if (!StringUtils.hasText(landingUrl)) {
            return null;
        }
        try {
            URI landingUri = new URI(toParseableUrl(landingUrl.trim()));
            String rawQuery = landingUri.getRawQuery();
            if (!StringUtils.hasText(rawQuery)) {
                return null;
            }
            String[] pairs = rawQuery.split("&");
            for (String pair : pairs) {
                int separatorIndex = pair.indexOf('=');
                String rawName = separatorIndex >= 0 ? pair.substring(0, separatorIndex) : pair;
                String decodedName = decode(rawName);
                if (!parameterName.equals(decodedName)) {
                    continue;
                }
                if (separatorIndex < 0 || separatorIndex == pair.length() - 1) {
                    return "";
                }
                return decode(pair.substring(separatorIndex + 1));
            }
            return null;
        } catch (Exception exception) {
            return null;
        }
    }

    private String toParseableUrl(String landingUrl) {
        return landingUrl.replace("{", "%7B").replace("}", "%7D");
    }

    private String decode(String value) throws UnsupportedEncodingException {
        return URLDecoder.decode(value, "UTF-8");
    }
}
