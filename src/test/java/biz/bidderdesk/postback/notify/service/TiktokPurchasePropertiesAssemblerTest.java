package biz.bidderdesk.postback.notify.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.notify.support.TiktokPurchaseEventProperties;
import biz.bidderdesk.postback.service.ChannelPromotionLinkService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TiktokPurchasePropertiesAssemblerTest {

    private final TiktokPurchasePropertiesAssembler assembler = new TiktokPurchasePropertiesAssembler();

    @Test
    void assemblesFullShopeeFields() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setPayoutLocal(new BigDecimal("68.50"));
        involveConversion.setUsdPayout(new BigDecimal("1.23"));
        involveConversion.setConversionCurrency("php");
        involveConversion.setOrderId("251570952240755 | 261222GKQPFNYV");
        involveConversion.setAdvertiserSub2("Cetakan nasi Sushi onigiri 5roll");
        involveConversion.setAdvertiserSub3("Perlengkapan Rumah");
        involveConversion.setAdvertiserSub4("EXISTING | APP");
        involveConversion.setAdvertiserSub5("1370930719 | C2C_NON_CB | ORDERED_IN_DIFFERENT_SHOP");

        TiktokPurchaseEventProperties properties = assembler.assemble(
                involveConversion, ChannelPromotionLinkService.FINAL_ADVERTISER_SHOPEE);

        assertEquals(new BigDecimal("68.50"), properties.getPayout());
        assertEquals("PHP", properties.getConversionCurrency());
        assertEquals("251570952240755 | 261222GKQPFNYV", properties.getOrderId());
        assertNull(properties.getContentId());
        assertEquals("Cetakan nasi Sushi onigiri 5roll", properties.getContentName());
        assertEquals("Perlengkapan Rumah", properties.getContentCategory());
        assertEquals("returning", properties.getCustomerType());
        assertEquals("1370930719", properties.getShopId());
    }

    @Test
    void assemblesSheinProductIdAndName() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setPayoutLocal(new BigDecimal("12.30"));
        involveConversion.setConversionCurrency("USD");
        involveConversion.setOrderId("USH1ABC");
        involveConversion.setAdvertiserSub2("123456789");
        involveConversion.setAdvertiserSub3("Shein Dress");
        involveConversion.setAdvertiserSub4("US");
        involveConversion.setAdvertiserSub5("1");

        TiktokPurchaseEventProperties properties = assembler.assemble(
                involveConversion, ChannelPromotionLinkService.FINAL_ADVERTISER_SHEIN);

        assertEquals("USH1ABC", properties.getOrderId());
        assertEquals("123456789", properties.getContentId());
        assertEquals("Shein Dress", properties.getContentName());
        assertNull(properties.getContentCategory());
        assertNull(properties.getCustomerType());
        assertNull(properties.getShopId());
    }

    @Test
    void assemblesTiktokShopSkuAsContentId() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setPayoutLocal(new BigDecimal("9.90"));
        involveConversion.setConversionCurrency("PHP");
        involveConversion.setOrderId("TTS-ORDER-1");
        involveConversion.setAdvertiserSub2("SKU-88");
        involveConversion.setAdvertiserSub3("Phone Case");
        involveConversion.setAdvertiserSub4("PRODUCT-11");
        involveConversion.setAdvertiserSub5("Shop Name");

        TiktokPurchaseEventProperties properties = assembler.assemble(
                involveConversion, ChannelPromotionLinkService.FINAL_ADVERTISER_TIKTOK_SHOP);

        assertEquals("TTS-ORDER-1", properties.getOrderId());
        assertEquals("SKU-88", properties.getContentId());
        assertEquals("Phone Case", properties.getContentName());
        assertNull(properties.getContentCategory());
        assertNull(properties.getCustomerType());
        assertNull(properties.getShopId());
    }

    @Test
    void tiktokShopFallsBackToProductIdWhenSkuMissing() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setAdvertiserSub3("Phone Case");
        involveConversion.setAdvertiserSub4("PRODUCT-11");

        TiktokPurchaseEventProperties properties = assembler.assemble(
                involveConversion, ChannelPromotionLinkService.FINAL_ADVERTISER_TIKTOK_SHOP);

        assertEquals("PRODUCT-11", properties.getContentId());
        assertEquals("Phone Case", properties.getContentName());
    }

    @Test
    void keepsProductNameWhenItContainsPipe() {
        InvolveConversion involveConversion = new InvolveConversion();
        involveConversion.setAdvertiserSub2(
                "CBD Fix Pro Supreme Hold Styling Spray 380ml | [6in1] Fix Pro + Collagen Repair Hair Serum Oil 3x10ml");

        TiktokPurchaseEventProperties properties = assembler.assemble(
                involveConversion, ChannelPromotionLinkService.FINAL_ADVERTISER_SHOPEE);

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

        TiktokPurchaseEventProperties properties = assembler.assemble(
                involveConversion, ChannelPromotionLinkService.FINAL_ADVERTISER_SHOPEE);

        assertNull(properties.getPayout());
        assertNull(properties.getConversionCurrency());
        assertNull(properties.getOrderId());
        assertNull(properties.getContentId());
        assertNull(properties.getContentName());
        assertNull(properties.getContentCategory());
        assertNull(properties.getCustomerType());
        assertNull(properties.getShopId());
    }
}
