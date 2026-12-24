package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.notify.support.TiktokPurchaseEventProperties;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TiktokPurchasePropertiesAssemblerTest {

    private final TiktokPurchasePropertiesAssembler assembler = new TiktokPurchasePropertiesAssembler();

    @Test
    void assemblesFullShopeeFields() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setUsdPayout(new BigDecimal("1.23"));
        involveConversion.setOrderId("251570952240755 | 261222GKQPFNYV");
        involveConversion.setAdvertiserSub2("Cetakan nasi Sushi onigiri 5roll");
        involveConversion.setAdvertiserSub3("Perlengkapan Rumah");
        involveConversion.setAdvertiserSub4("EXISTING | APP");
        involveConversion.setAdvertiserSub5("1370930719 | C2C_NON_CB | ORDERED_IN_DIFFERENT_SHOP");

        TiktokPurchaseEventProperties properties = assembler.assemble(involveConversion);

        assertEquals(new BigDecimal("1.23"), properties.getUsdPayout());
        assertEquals("251570952240755 | 261222GKQPFNYV", properties.getOrderId());
        assertEquals("Cetakan nasi Sushi onigiri 5roll", properties.getContentName());
        assertEquals("Perlengkapan Rumah", properties.getContentCategory());
        assertEquals("returning", properties.getCustomerType());
        assertEquals("1370930719", properties.getShopId());
    }

    @Test
    void keepsProductNameWhenItContainsPipe() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setAdvertiserSub2(
                "CBD Fix Pro Supreme Hold Styling Spray 380ml | [6in1] Fix Pro + Collagen Repair Hair Serum Oil 3x10ml");

        TiktokPurchaseEventProperties properties = assembler.assemble(involveConversion);

        assertEquals(
                "CBD Fix Pro Supreme Hold Styling Spray 380ml | [6in1] Fix Pro + Collagen Repair Hair Serum Oil 3x10ml",
                properties.getContentName());
    }

    @Test
    void mapsNewAndExistingCustomerTypeVariants() {
        assertEquals("new", assembler.resolveCustomerType("NEW | APP"));
        assertEquals("new", assembler.resolveCustomerType("NEW | WEB"));
        assertEquals("new", assembler.resolveCustomerType("New"));
        assertEquals("returning", assembler.resolveCustomerType("EXISTING | APP"));
        assertEquals("returning", assembler.resolveCustomerType("EXISTING | WEB"));
        assertEquals("returning", assembler.resolveCustomerType("Existing"));
    }

    @Test
    void skipsUnknownCustomerType() {
        assertNull(assembler.resolveCustomerType("APP"));
        assertNull(assembler.resolveCustomerType(" "));
        assertNull(assembler.resolveCustomerType(null));
    }

    @Test
    void usesNumericShopIdOnly() {
        assertEquals("1370930719", assembler.resolveShopId("1370930719 | C2C_NON_CB | ORDERED_IN_DIFFERENT_SHOP"));
        assertEquals("322065714", assembler.resolveShopId("322065714"));
        assertNull(assembler.resolveShopId("Shopee Mall(Non-CB)"));
        assertNull(assembler.resolveShopId("Star Seller(Non-CB)"));
        assertNull(assembler.resolveShopId(null));
    }

    @Test
    void leavesOptionalFieldsEmptyWhenMissing() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setUsdPayout(new BigDecimal("0.50"));

        TiktokPurchaseEventProperties properties = assembler.assemble(involveConversion);

        assertEquals(new BigDecimal("0.50"), properties.getUsdPayout());
        assertNull(properties.getOrderId());
        assertNull(properties.getContentName());
        assertNull(properties.getContentCategory());
        assertNull(properties.getCustomerType());
        assertNull(properties.getShopId());
    }
}
