package biz.bidderdesk.postback.web;

import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.service.ApiClientAuthenticationService;
import biz.bidderdesk.postback.service.PostbackIngestResult;
import biz.bidderdesk.postback.service.PostbackIngestService;
import biz.bidderdesk.postback.service.PostbackIngestServiceRegistry;
import biz.bidderdesk.postback.service.PostbackParseException;
import biz.bidderdesk.postback.service.RawPostbackRequestLogger;
import biz.bidderdesk.postback.web.dto.PostbackIngestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostbackControllerTest {

    private ApiClientAuthenticationService authenticationService;
    private PostbackIngestService involveIngestService;
    private PostbackController postbackController;

    @BeforeEach
    void setUp() throws Exception {
        authenticationService = mock(ApiClientAuthenticationService.class);
        involveIngestService = mock(PostbackIngestService.class);
        when(involveIngestService.platform()).thenReturn("involve");
        when(involveIngestService.channel()).thenReturn("involve_postback");
        when(involveIngestService.ingest(any(ApiClient.class), anyString(), anyMap()))
                .thenReturn(new PostbackIngestResult("conv-100"));

        postbackController = new PostbackController(
                authenticationService,
                new PostbackIngestServiceRegistry(Collections.singletonList(involveIngestService)),
                mock(RawPostbackRequestLogger.class));
    }

    @Test
    void involvePathUsesInvolveIngestService() throws Exception {
        ApiClient apiClient = involveClient();
        when(authenticationService.authenticate("key-1")).thenReturn(apiClient);

        ResponseEntity<PostbackIngestResponse> response = postbackController.ingestPostback(
                "involve", query("key-1"), request());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("accepted", response.getBody().getResult());
        assertEquals("conv-100", response.getBody().getConversionId());
        verify(involveIngestService).ingest(any(ApiClient.class), anyString(), anyMap());
    }

    @Test
    void parseFailureReturnsBadRequest() throws Exception {
        ApiClient apiClient = involveClient();
        when(authenticationService.authenticate("key-1")).thenReturn(apiClient);
        when(involveIngestService.ingest(any(ApiClient.class), anyString(), anyMap()))
                .thenThrow(new PostbackParseException("missing_or_blank:conversion_id"));

        ResponseEntity<PostbackIngestResponse> response = postbackController.ingestPostback(
                "involve", query("key-1"), request());

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("invalid", response.getBody().getResult());
        assertEquals(null, response.getBody().getConversionId());
    }

    @Test
    void unknownPlatformIsRejectedBeforeIngest() throws Exception {
        ResponseEntity<PostbackIngestResponse> response = postbackController.ingestPostback(
                "other", query("key-1"), request());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("unknown_platform", response.getBody().getResult());
        verify(involveIngestService, never()).ingest(any(ApiClient.class), anyString(), anyMap());
    }

    @Test
    void involveKeyCannotIngestOnAnotherPlatformPath() throws Exception {
        PostbackIngestService otherIngestService = mock(PostbackIngestService.class);
        when(otherIngestService.platform()).thenReturn("other");
        when(otherIngestService.channel()).thenReturn("other_postback");
        postbackController = new PostbackController(
                authenticationService,
                new PostbackIngestServiceRegistry(java.util.Arrays.asList(involveIngestService, otherIngestService)),
                mock(RawPostbackRequestLogger.class));
        when(authenticationService.authenticate("key-1")).thenReturn(involveClient());

        ResponseEntity<PostbackIngestResponse> response = postbackController.ingestPostback(
                "other", query("key-1"), request());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("unauthorized", response.getBody().getResult());
        verify(otherIngestService, never()).ingest(any(ApiClient.class), anyString(), anyMap());
    }

    private ApiClient involveClient() {
        ApiClient apiClient = new ApiClient();
        apiClient.setId(1L);
        apiClient.setChannel("involve_postback");
        return apiClient;
    }

    private Map<String, String> query(String accessKey) {
        Map<String, String> queryParameters = new HashMap<String, String>();
        queryParameters.put("access_key", accessKey);
        queryParameters.put("conversion_id", "conv-100");
        return queryParameters;
    }

    private MockHttpServletRequest request() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/postback/involve");
        request.setQueryString("access_key=key-1&conversion_id=conv-100");
        return request;
    }
}
