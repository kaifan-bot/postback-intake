package biz.bidderdesk.postback.notify.support;

import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Component
public class TiktokEventsApiClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(TiktokEventsApiClient.class);

    private final TiktokNotifyProperties tiktokNotifyProperties;
    private final RestTemplate restTemplate;

    public TiktokEventsApiClient(TiktokNotifyProperties tiktokNotifyProperties) {
        this.tiktokNotifyProperties = tiktokNotifyProperties;
        this.restTemplate = new RestTemplate();
    }

    public TiktokEventsApiResult sendPurchaseEvent(String accessToken,
                                                          String eventSourceId,
                                                          String eventId,
                                                          long eventTimeEpochSeconds,
                                                          String tiktokClickId,
                                                          String clientIpAddress,
                                                          String userAgent,
                                                          TiktokPurchaseEventProperties purchaseEventProperties) {
        JSONObject requestBody = buildPurchaseRequestBody(
                eventSourceId,
                eventId,
                eventTimeEpochSeconds,
                tiktokClickId,
                clientIpAddress,
                userAgent,
                purchaseEventProperties);

        String requestUrl = trimTrailingSlash(tiktokNotifyProperties.getTiktok().getApiBaseUrl())
                + tiktokNotifyProperties.getTiktok().getEventTrackPath();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set("Access-Token", accessToken);

        HttpEntity<String> httpEntity = new HttpEntity<String>(requestBody.toJSONString(), headers);

        try {
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    requestUrl, HttpMethod.POST, httpEntity, String.class);
            return interpretSuccessResponse(responseEntity.getStatusCodeValue(), responseEntity.getBody());
        } catch (HttpStatusCodeException httpStatusCodeException) {
            int statusCode = httpStatusCodeException.getRawStatusCode();
            String responseBody = httpStatusCodeException.getResponseBodyAsString();
            if (statusCode == 429) {
                Long retryAfterMilliseconds = parseRetryAfterMilliseconds(
                        httpStatusCodeException.getResponseHeaders());
                return TiktokEventsApiResult.rateLimited(statusCode, responseBody, retryAfterMilliseconds);
            }
            LOGGER.warn("tiktok events api http error statusCode={} body={}", statusCode, responseBody);
            return TiktokEventsApiResult.failed(statusCode, responseBody);
        } catch (Exception exception) {
            LOGGER.error("tiktok events api call failed eventId={}", eventId, exception);
            return TiktokEventsApiResult.failed(0, exception.getMessage());
        }
    }

    JSONObject buildPurchaseRequestBody(String eventSourceId,
                                        String eventId,
                                        long eventTimeEpochSeconds,
                                        String tiktokClickId,
                                        String clientIpAddress,
                                        String userAgent,
                                        TiktokPurchaseEventProperties purchaseEventProperties) {
        JSONObject eventItem = new JSONObject();
        eventItem.put("event", tiktokNotifyProperties.getTiktok().getEventName());
        eventItem.put("event_time", eventTimeEpochSeconds);
        eventItem.put("event_id", eventId);

        JSONObject userObject = new JSONObject();
        userObject.put("ttclid", tiktokClickId);
        if (clientIpAddress != null && !clientIpAddress.trim().isEmpty()) {
            userObject.put("ip", clientIpAddress.trim());
        }
        if (userAgent != null && !userAgent.trim().isEmpty()) {
            userObject.put("user_agent", userAgent.trim());
        }
        eventItem.put("user", userObject);
        eventItem.put("properties", buildPropertiesObject(purchaseEventProperties));

        JSONArray dataArray = new JSONArray();
        dataArray.add(eventItem);

        JSONObject requestBody = new JSONObject();
        requestBody.put("event_source", "web");
        requestBody.put("event_source_id", eventSourceId);
        requestBody.put("data", dataArray);
        return requestBody;
    }

    JSONObject buildPropertiesObject(TiktokPurchaseEventProperties purchaseEventProperties) {
        JSONObject propertiesObject = new JSONObject();
        if (purchaseEventProperties != null) {
            propertiesObject.put("currency", purchaseEventProperties.getConversionCurrency());
            propertiesObject.put("value", purchaseEventProperties.getPayout());
            putIfHasText(propertiesObject, "order_id", purchaseEventProperties.getOrderId());
            putIfHasText(propertiesObject, "customer_type", purchaseEventProperties.getCustomerType());
            putIfHasText(propertiesObject, "shop_id", purchaseEventProperties.getShopId());
            JSONObject contentObject = buildContentObject(purchaseEventProperties);
            if (contentObject != null) {
                JSONArray contentsArray = new JSONArray();
                contentsArray.add(contentObject);
                propertiesObject.put("contents", contentsArray);
            }
        }
        return propertiesObject;
    }

    private JSONObject buildContentObject(TiktokPurchaseEventProperties purchaseEventProperties) {
        boolean hasContentId = hasText(purchaseEventProperties.getContentId());
        boolean hasContentName = hasText(purchaseEventProperties.getContentName());
        boolean hasContentCategory = hasText(purchaseEventProperties.getContentCategory());
        if (!hasContentId && !hasContentName && !hasContentCategory) {
            return null;
        }
        JSONObject contentObject = new JSONObject();
        if (hasContentId) {
            contentObject.put("content_id", purchaseEventProperties.getContentId().trim());
        }
        if (hasContentName) {
            contentObject.put("content_name", purchaseEventProperties.getContentName().trim());
        }
        if (hasContentCategory) {
            contentObject.put("content_category", purchaseEventProperties.getContentCategory().trim());
        }
        return contentObject;
    }

    private void putIfHasText(JSONObject jsonObject, String fieldName, String fieldValue) {
        if (hasText(fieldValue)) {
            jsonObject.put(fieldName, fieldValue.trim());
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private TiktokEventsApiResult interpretSuccessResponse(int httpStatusCode, String responseBody) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return TiktokEventsApiResult.success(httpStatusCode, responseBody);
        }
        try {
            JSONObject bodyObject = JSON.parseObject(responseBody);
            Integer code = bodyObject.getInteger("code");
            if (code != null && code.intValue() != 0) {
                if (code.intValue() == 40100 || code.intValue() == 40133) {
                    // TikTok 常见限流业务码，出现时按限流处理
                    return TiktokEventsApiResult.rateLimited(httpStatusCode, responseBody, null);
                }
                LOGGER.warn("tiktok events api business error code={} body={}", code, responseBody);
                return TiktokEventsApiResult.failed(httpStatusCode, responseBody);
            }
        } catch (Exception exception) {
            LOGGER.debug("tiktok response parse skipped body={}", responseBody);
        }
        return TiktokEventsApiResult.success(httpStatusCode, responseBody);
    }

    private Long parseRetryAfterMilliseconds(HttpHeaders responseHeaders) {
        if (responseHeaders == null) {
            return null;
        }
        String retryAfterHeader = responseHeaders.getFirst("Retry-After");
        if (retryAfterHeader == null || retryAfterHeader.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(retryAfterHeader.trim()) * 1000L;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String trimTrailingSlash(String value) {
        if (value == null) {
            return "";
        }
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
