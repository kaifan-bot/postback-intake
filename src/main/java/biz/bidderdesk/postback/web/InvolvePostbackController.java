package biz.bidderdesk.postback.web;

import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.service.ApiClientAuthenticationService;
import biz.bidderdesk.postback.service.InvolvePostbackIngestService;
import biz.bidderdesk.postback.service.InvolvePostbackParseException;
import biz.bidderdesk.postback.service.RawPostbackRequestLogger;
import biz.bidderdesk.postback.web.dto.PostbackIngestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/postback/involve")
public class InvolvePostbackController {

    private static final Logger LOGGER = LoggerFactory.getLogger(InvolvePostbackController.class);

    private final ApiClientAuthenticationService apiClientAuthenticationService;
    private final InvolvePostbackIngestService involvePostbackIngestService;
    private final RawPostbackRequestLogger rawPostbackRequestLogger;

    public InvolvePostbackController(ApiClientAuthenticationService apiClientAuthenticationService,
                                     InvolvePostbackIngestService involvePostbackIngestService,
                                     RawPostbackRequestLogger rawPostbackRequestLogger) {
        this.apiClientAuthenticationService = apiClientAuthenticationService;
        this.involvePostbackIngestService = involvePostbackIngestService;
        this.rawPostbackRequestLogger = rawPostbackRequestLogger;
    }

    @GetMapping
    public ResponseEntity<PostbackIngestResponse> ingestInvolvePostback(
            @RequestParam Map<String, String> queryParameters,
            HttpServletRequest httpServletRequest) {

        String requestId = UUID.randomUUID().toString().replace("-", "");
        String accessKey = queryParameters.get("access_key");
        String queryString = httpServletRequest.getQueryString();
        String clientIpAddress = httpServletRequest.getRemoteAddr();

        ApiClient apiClient = apiClientAuthenticationService.authenticate(accessKey);
        if (apiClient == null) {
            rawPostbackRequestLogger.logIncomingRequest(
                    requestId, null, httpServletRequest.getMethod(),
                    httpServletRequest.getRequestURI(), maskAccessKey(queryString),
                    clientIpAddress, null, null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new PostbackIngestResponse(requestId, null, "unauthorized"));
        }

        try {
            InvolveConversion involveConversion = involvePostbackIngestService.ingest(
                    apiClient, requestId, new HashMap<String, String>(queryParameters));
            rawPostbackRequestLogger.logIncomingRequest(
                    requestId, apiClient.getId(), httpServletRequest.getMethod(),
                    httpServletRequest.getRequestURI(), maskAccessKey(queryString),
                    clientIpAddress, Boolean.TRUE, involveConversion.getConversionId());
            return ResponseEntity.ok(new PostbackIngestResponse(
                    requestId, involveConversion.getConversionId(), "accepted"));
        } catch (InvolvePostbackParseException parseException) {
            LOGGER.warn("involve postback parse failed requestId={} reason={}",
                    requestId, parseException.getMessage());
            rawPostbackRequestLogger.logIncomingRequest(
                    requestId, apiClient.getId(), httpServletRequest.getMethod(),
                    httpServletRequest.getRequestURI(), maskAccessKey(queryString),
                    clientIpAddress, Boolean.FALSE, queryParameters.get("conversion_id"));
            return ResponseEntity.ok(new PostbackIngestResponse(requestId, null, "invalid"));
        }
    }

    private String maskAccessKey(String queryString) {
        if (queryString == null) {
            return null;
        }
        return queryString.replaceAll("(?i)(access_key=)[^&]*", "$1***");
    }
}
