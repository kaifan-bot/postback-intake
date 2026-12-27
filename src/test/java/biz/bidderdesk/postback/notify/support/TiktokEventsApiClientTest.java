package biz.bidderdesk.postback.notify.support;

import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class TiktokEventsApiClientTest {

    private TiktokEventsApiClient tiktokEventsApiClient;

    @BeforeEach
    void setUp() {
        tiktokEventsApiClient = new TiktokEventsApiClient(new TiktokNotifyProperties());
    }

    @Test
    void includesOptionalPurchasePropertiesWhenPresent() {
        TiktokPurchaseEventProperties purchaseEventProperties = new TiktokPurchaseEventProperties(
                new BigDecimal("1.23"),
                "PHP",
                "251570952240755 | 261222GKQPFNYV",
                null,
                "Cetakan nasi Sushi onigiri 5roll",
                "Perlengkapan Rumah",
                "returning",
                "1370930719");

        JSONObject requestBody = tiktokEventsApiClient.buildPurchaseRequestBody(
                "PIXELCODE",
                "6dcd7afd-4a72-4c01-abb0-d744cc7435ea",
                1766400000L,
                "ttclid-value",
                "1.1.1.1",
                "Mozilla/5.0",
                purchaseEventProperties);

        JSONObject eventObject = requestBody.getJSONArray("data").getJSONObject(0);
        assertEquals("6dcd7afd-4a72-4c01-abb0-d744cc7435ea", eventObject.getString("event_id"));

        JSONObject propertiesObject = eventObject.getJSONObject("properties");
        assertEquals("PHP", propertiesObject.getString("currency"));
        assertEquals(new BigDecimal("1.23"), propertiesObject.getBigDecimal("value"));
        assertEquals("251570952240755 | 261222GKQPFNYV", propertiesObject.getString("order_id"));
        assertEquals("returning", propertiesObject.getString("customer_type"));
        assertEquals("1370930719", propertiesObject.getString("shop_id"));

        JSONArray contentsArray = propertiesObject.getJSONArray("contents");
        assertEquals(1, contentsArray.size());
        JSONObject contentObject = contentsArray.getJSONObject(0);
        assertEquals("Cetakan nasi Sushi onigiri 5roll", contentObject.getString("content_name"));
        assertEquals("Perlengkapan Rumah", contentObject.getString("content_category"));
        assertNull(contentObject.getString("content_id"));
    }

    @Test
    void omitsOptionalPurchasePropertiesWhenMissing() {
        TiktokPurchaseEventProperties purchaseEventProperties = new TiktokPurchaseEventProperties(
                new BigDecimal("0.50"),
                "THB",
                null,
                null,
                null,
                null,
                null,
                null);

        JSONObject propertiesObject = tiktokEventsApiClient.buildPropertiesObject(purchaseEventProperties);

        assertEquals("THB", propertiesObject.getString("currency"));
        assertEquals(new BigDecimal("0.50"), propertiesObject.getBigDecimal("value"));
        assertFalse(propertiesObject.containsKey("order_id"));
        assertFalse(propertiesObject.containsKey("customer_type"));
        assertFalse(propertiesObject.containsKey("shop_id"));
        assertFalse(propertiesObject.containsKey("contents"));
    }

    @Test
    void sendsContentsWhenOnlyProductNamePresent() {
        TiktokPurchaseEventProperties purchaseEventProperties = new TiktokPurchaseEventProperties(
                new BigDecimal("0.50"),
                "PHP",
                null,
                null,
                "Product | With Pipe",
                null,
                null,
                null);

        JSONObject propertiesObject = tiktokEventsApiClient.buildPropertiesObject(purchaseEventProperties);
        JSONObject contentObject = propertiesObject.getJSONArray("contents").getJSONObject(0);

        assertEquals("Product | With Pipe", contentObject.getString("content_name"));
        assertFalse(contentObject.containsKey("content_category"));
    }

    @Test
    void sendsContentsWhenOnlyContentIdPresent() {
        TiktokPurchaseEventProperties purchaseEventProperties = new TiktokPurchaseEventProperties(
                new BigDecimal("0.50"),
                "USD",
                "USH1ABC",
                "123456789",
                null,
                null,
                null,
                null);

        JSONObject propertiesObject = tiktokEventsApiClient.buildPropertiesObject(purchaseEventProperties);
        JSONObject contentObject = propertiesObject.getJSONArray("contents").getJSONObject(0);

        assertEquals("123456789", contentObject.getString("content_id"));
        assertFalse(contentObject.containsKey("content_name"));
        assertFalse(contentObject.containsKey("content_category"));
    }
}
