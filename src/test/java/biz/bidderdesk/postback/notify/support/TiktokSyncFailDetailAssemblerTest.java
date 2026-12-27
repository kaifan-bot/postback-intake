package biz.bidderdesk.postback.notify.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TiktokSyncFailDetailAssemblerTest {

    private final TiktokSyncFailDetailAssembler assembler = new TiktokSyncFailDetailAssembler();

    @Test
    void extractsTiktokBusinessCodeAndMessage() {
        TiktokEventsApiResult apiResult = TiktokEventsApiResult.failed(
                400, "{\"code\":40002,\"message\":\"Invalid ttclid\"}");

        String detail = assembler.assemble(apiResult);

        assertEquals("http_status=400, tiktok_code=40002, message=Invalid ttclid", detail);
    }

    @Test
    void keepsHttpStatusWhenResponseIsPlainText() {
        TiktokEventsApiResult apiResult = TiktokEventsApiResult.failed(500, "upstream timeout");

        String detail = assembler.assemble(apiResult);

        assertEquals("http_status=500, message=upstream timeout", detail);
    }

    @Test
    void masksAccessTokenAndTruncatesLongDetail() {
        StringBuilder longMessage = new StringBuilder("Access-Token=secret-token-value ");
        for (int index = 0; index < 600; index++) {
            longMessage.append("x");
        }
        TiktokEventsApiResult apiResult = TiktokEventsApiResult.failed(400, longMessage.toString());

        String detail = assembler.assemble(apiResult);

        assertFalse(detail.contains("secret-token-value"));
        assertTrue(detail.contains("Access-Token=***"));
        assertEquals(TiktokSyncFailDetailAssembler.MAXIMUM_DETAIL_LENGTH, detail.length());
    }
}
