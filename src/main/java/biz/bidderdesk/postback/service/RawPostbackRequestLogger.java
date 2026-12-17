package biz.bidderdesk.postback.service;

import com.alibaba.fastjson2.JSONObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class RawPostbackRequestLogger {

    private static final Logger RAW_POSTBACK_LOGGER = LogManager.getLogger("biz.bidderdesk.postback.raw");

    public void logIncomingRequest(String requestId,
                                   Long apiClientId,
                                   String httpMethod,
                                   String requestPath,
                                   String queryString,
                                   String clientIpAddress,
                                   Boolean parseSucceeded,
                                   String conversionId) {
        JSONObject payload = new JSONObject();
        payload.put("receivedAt", Instant.now().toString());
        payload.put("requestId", requestId);
        payload.put("apiClientId", apiClientId);
        payload.put("httpMethod", httpMethod);
        payload.put("requestPath", requestPath);
        payload.put("queryString", queryString);
        payload.put("clientIpAddress", clientIpAddress);
        payload.put("parseSucceeded", parseSucceeded);
        payload.put("conversionId", conversionId);
        RAW_POSTBACK_LOGGER.info(payload.toJSONString());
    }
}
