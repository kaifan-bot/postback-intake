package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvolvePostbackParameterParserTest {

    private final InvolvePostbackParameterParser parser = new InvolvePostbackParameterParser();

    @Test
    void parsesInvolveMacrosIntoSemanticFields() throws Exception {
        Map<String, String> queryParameters = new HashMap<String, String>();
        queryParameters.put("conversion_id", "conv-100");
        queryParameters.put("status", "Approved");
        queryParameters.put("datetime_conversion", "2026-12-17 10:00:00");
        queryParameters.put("usd_payout", "1.25");
        queryParameters.put("usd_sale_amount", "10.00");
        queryParameters.put("aff_sub", "channel-user-1");
        queryParameters.put("aff_sub3", "ttclid-value");
        queryParameters.put("adv_sub", "advertiser-custom");

        InvolveConversion involveConversion = parser.parse(queryParameters);

        assertEquals("conv-100", involveConversion.getConversionId());
        assertEquals("Approved", involveConversion.getStatus());
        assertEquals(new BigDecimal("1.25"), involveConversion.getUsdPayout());
        assertEquals(new BigDecimal("10.00"), involveConversion.getUsdSaleAmount());
        assertEquals("channel-user-1", involveConversion.getAffiliateSub1());
        assertEquals("ttclid-value", involveConversion.getAffiliateSub3());
        assertEquals("advertiser-custom", involveConversion.getAdvertiserSub1());
        // 2026-12-17 10:00:00 Asia/Shanghai 等于 2026-12-17T02:00:00Z
        assertEquals("2026-12-17T02:00:00Z", involveConversion.getDatetimeConversion().toString());
    }

    @Test
    void rejectsMissingUsdPayout() {
        Map<String, String> queryParameters = new HashMap<String, String>();
        queryParameters.put("conversion_id", "conv-100");
        queryParameters.put("status", "Approved");
        queryParameters.put("datetime_conversion", "2026-12-17 10:00:00");

        assertThrows(InvolvePostbackParseException.class, new org.junit.jupiter.api.function.Executable() {
            @Override
            public void execute() throws Throwable {
                parser.parse(queryParameters);
            }
        });
    }
}
