package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SheinOfferResolverTest {

    private SheinOfferResolver resolver;

    @BeforeEach
    void setUp() {
        TiktokNotifyProperties properties = new TiktokNotifyProperties();
        properties.setSheinOfferNameKeyword("Shein");
        properties.setSheinOfferIds(Collections.<String>emptyList());
        resolver = new SheinOfferResolver(properties);
    }

    @Test
    void recognizesSheinByOfferName() {
        InvolveConversion conversion = new InvolveConversion();
        conversion.setOfferName("Shein Global - CPS");
        assertTrue(resolver.isSheinOffer(conversion));
    }

    @Test
    void recognizesSheinByConfiguredOfferId() {
        TiktokNotifyProperties properties = new TiktokNotifyProperties();
        properties.setSheinOfferIds(Collections.singletonList("1001"));
        SheinOfferResolver offerIdResolver = new SheinOfferResolver(properties);

        InvolveConversion conversion = new InvolveConversion();
        conversion.setOfferId("1001");
        conversion.setOfferName("Other Offer");
        assertTrue(offerIdResolver.isSheinOffer(conversion));
    }

    @Test
    void shopeeIsNotShein() {
        InvolveConversion conversion = new InvolveConversion();
        conversion.setOfferName("Shopee PH - CPS");
        assertFalse(resolver.isSheinOffer(conversion));
    }

    @Test
    void negativeSaleIsNegativeAmount() {
        InvolveConversion conversion = new InvolveConversion();
        conversion.setUsdSaleAmount(new BigDecimal("-3.57"));
        conversion.setUsdPayout(new BigDecimal("-0.38"));
        assertTrue(resolver.isNegativeAmount(conversion));
    }
}
