package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ApiClient;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PostbackIngestServiceRegistryTest {

    @Test
    void findsServiceByPlatformName() {
        PostbackIngestService involveService = new StubPostbackIngestService("involve", "involve_postback");
        PostbackIngestServiceRegistry registry = new PostbackIngestServiceRegistry(
                Collections.singletonList(involveService));

        assertSame(involveService, registry.findByPlatform("involve"));
        assertSame(involveService, registry.findByPlatform("Involve"));
        assertNull(registry.findByPlatform("other"));
    }

    private static class StubPostbackIngestService implements PostbackIngestService {

        private final String platform;
        private final String channel;

        private StubPostbackIngestService(String platform, String channel) {
            this.platform = platform;
            this.channel = channel;
        }

        @Override
        public String platform() {
            return platform;
        }

        @Override
        public String channel() {
            return channel;
        }

        @Override
        public PostbackIngestResult ingest(ApiClient apiClient,
                                           String requestId,
                                           Map<String, String> queryParameters) {
            return new PostbackIngestResult("conv-1");
        }
    }
}
