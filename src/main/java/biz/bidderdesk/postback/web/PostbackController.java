package biz.bidderdesk.postback.web;

import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.service.ApiClientAuthenticationService;
import biz.bidderdesk.postback.service.PostbackIngestResult;
import biz.bidderdesk.postback.service.PostbackIngestService;
import biz.bidderdesk.postback.service.PostbackIngestServiceRegistry;
import biz.bidderdesk.postback.service.PostbackParseException;
import biz.bidderdesk.postback.service.RawPostbackRequestLogger;
import biz.bidderdesk.postback.web.dto.PostbackIngestResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/postback/{platform}")
public class PostbackController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PostbackController.class);

    private final ApiClientAuthenticationService apiClientAuthenticationService;
    private final PostbackIngestServiceRegistry postbackIngestServiceRegistry;
    private final RawPostbackRequestLogger rawPostbackRequestLogger;

    public PostbackController(ApiClientAuthenticationService apiClientAuthenticationService,
                              PostbackIngestServiceRegistry postbackIngestServiceRegistry,
                              RawPostbackRequestLogger rawPostbackRequestLogger) {
        this.apiClientAuthenticationService = apiClientAuthenticationService;
        this.postbackIngestServiceRegistry = postbackIngestServiceRegistry;
        this.rawPostbackRequestLogger = rawPostbackRequestLogger;
    }

    @GetMapping
    public ResponseEntity<PostbackIngestResponse> ingestPostback(
            @PathVariable("platform") String platform,
            @RequestParam Map<String, String> queryParameters,
            HttpServletRequest httpServletRequest) {

        String requestId = UUID.randomUUID().toString().replace("-", "");
        String accessKey = queryParameters.get("access_key");
        String queryString = httpServletRequest.getQueryString();
        String clientIpAddress = httpServletRequest.getRemoteAddr();

        PostbackIngestService postbackIngestService = postbackIngestServiceRegistry.findByPlatform(platform);
        if (postbackIngestService == null) {
            rawPostbackRequestLogger.logIncomingRequest(
                    requestId, null, httpServletRequest.getMethod(),
                    httpServletRequest.getRequestURI(), maskAccessKey(queryString),
                    clientIpAddress, null, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new PostbackIngestResponse(requestId, null, "unknown_platform"));
        }

        ApiClient apiClient = apiClientAuthenticationService.authenticate(accessKey);
        if (apiClient == null || !postbackIngestService.channel().equals(apiClient.getChannel())) {
            rawPostbackRequestLogger.logIncomingRequest(
                    requestId, apiClient == null ? null : apiClient.getId(), httpServletRequest.getMethod(),
                    httpServletRequest.getRequestURI(), maskAccessKey(queryString),
                    clientIpAddress, null, null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new PostbackIngestResponse(requestId, null, "unauthorized"));
        }

        try {
            PostbackIngestResult ingestResult = postbackIngestService.ingest(
                    apiClient, requestId, new HashMap<String, String>(queryParameters));
            rawPostbackRequestLogger.logIncomingRequest(
                    requestId, apiClient.getId(), httpServletRequest.getMethod(),
                    httpServletRequest.getRequestURI(), maskAccessKey(queryString),
                    clientIpAddress, Boolean.TRUE, ingestResult.getConversionId());
            return ResponseEntity.ok(new PostbackIngestResponse(
                    requestId, ingestResult.getConversionId(), "accepted"));
        } catch (PostbackParseException parseException) {
            LOGGER.warn("postback parse failed platform={} requestId={} reason={}",
                    platform, requestId, parseException.getMessage());
            rawPostbackRequestLogger.logIncomingRequest(
                    requestId, apiClient.getId(), httpServletRequest.getMethod(),
                    httpServletRequest.getRequestURI(), maskAccessKey(queryString),
                    clientIpAddress, Boolean.FALSE, queryParameters.get("conversion_id"));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new PostbackIngestResponse(requestId, null, "invalid"));
        }
    }

    private String maskAccessKey(String queryString) {
        if (queryString == null) {
            return null;
        }
        return queryString.replaceAll("(?i)(access_key=)[^&]*", "$1***");
    }
}
