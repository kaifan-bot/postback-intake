package biz.bidderdesk.postback.notify.support;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 把 TikTok 接口失败结果收成运营可看的短说明，不保存完整响应。
 */
@Component
public class TiktokSyncFailDetailAssembler {

    public static final int MAXIMUM_DETAIL_LENGTH = 512;

    public String assemble(TiktokEventsApiResult apiResult) {
        if (apiResult == null) {
            return truncate("tiktok api failed");
        }
        StringBuilder detail = new StringBuilder();
        detail.append("http_status=").append(apiResult.getHttpStatusCode());

        String responseBody = apiResult.getResponseBody();
        Integer tiktokCode = null;
        String tiktokMessage = null;
        if (StringUtils.hasText(responseBody)) {
            try {
                JSONObject bodyObject = JSON.parseObject(responseBody);
                if (bodyObject != null) {
                    tiktokCode = bodyObject.getInteger("code");
                    tiktokMessage = firstText(bodyObject.getString("message"), bodyObject.getString("msg"));
                }
            } catch (Exception ignored) {
                tiktokMessage = responseBody;
            }
        }
        if (tiktokCode != null) {
            detail.append(", tiktok_code=").append(tiktokCode);
        }
        if (StringUtils.hasText(tiktokMessage)) {
            detail.append(", message=").append(sanitize(tiktokMessage));
        } else if (StringUtils.hasText(responseBody) && tiktokCode == null) {
            detail.append(", response=").append(sanitize(responseBody));
        }
        return truncate(detail.toString());
    }

    private String firstText(String primary, String fallback) {
        if (StringUtils.hasText(primary)) {
            return primary;
        }
        return fallback;
    }

    private String sanitize(String value) {
        String sanitized = value.replaceAll("(?i)(access[-_]?token[=:]\\s*)[^,\\s]+", "$1***");
        return sanitized.replaceAll("\\s+", " ").trim();
    }

    private String truncate(String value) {
        if (value == null) {
            return null;
        }
        if (value.length() <= MAXIMUM_DETAIL_LENGTH) {
            return value;
        }
        return value.substring(0, MAXIMUM_DETAIL_LENGTH);
    }
}
