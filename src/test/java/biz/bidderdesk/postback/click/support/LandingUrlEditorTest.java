package biz.bidderdesk.postback.click.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LandingUrlEditorTest {

    private final LandingUrlEditor editor = new LandingUrlEditor();

    @Test
    void acceptsHttpLandingUrlsAndRejectsInvalidOnes() {
        assertTrue(editor.isRedirectableLandingUrl(
                "https://onelink.shein.com/10/4ivi7j3cevpg?click_id=dl.5043.1074449.a.b.{CLICK_ID}.d.e"));
        assertTrue(editor.isRedirectableLandingUrl(
                "https://s.shopee.co.id/7KwAf5dsye?affiliate_id=11106860001&sub_id=1074449-DIRECTLINK--103902-fk814.{CLICK_ID}"));
        assertTrue(editor.isRedirectableLandingUrl(
                "https://www.tiktok.com/view/product/1730301365614840521?event_id=dl.5005.970044.sub1.sub2.{CLICK_ID}.sub4.sub5"));
        assertFalse(editor.isRedirectableLandingUrl("javascript:alert(1)"));
        assertFalse(editor.isRedirectableLandingUrl("not-a-url"));
    }

    @Test
    void replacesClickIdPlaceholder() {
        String landingUrl = "https://onelink.shein.com/10/4ivi7j3cevpg?click_id=dl.5043.1074449.sg_sheinbr1.{CLICK_ID}";
        assertEquals("https://onelink.shein.com/10/4ivi7j3cevpg?click_id=dl.5043.1074449.sg_sheinbr1.click-100",
                editor.replaceClickIdPlaceholder(landingUrl, "{CLICK_ID}", "click-100"));
        assertEquals("https://onelink.shein.com/10/4ivi7j3cevpg?click_id=dl.5043.1074449.sg_sheinbr1.",
                editor.replaceClickIdPlaceholder(landingUrl, "{CLICK_ID}", ""));
    }
}
