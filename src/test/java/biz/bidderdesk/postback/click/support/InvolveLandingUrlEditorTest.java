package biz.bidderdesk.postback.click.support;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvolveLandingUrlEditorTest {

    private final InvolveLandingUrlEditor editor = new InvolveLandingUrlEditor();

    @Test
    void allowsInvolveHostsAndRejectsOthers() {
        assertTrue(editor.isAllowedLandingUrl(
                "https://invl.me/offer?aff_sub=sg_sheinbr1&aff_sub3={CLICK_ID}",
                Arrays.asList("invl.me", "invol.co")));
        assertFalse(editor.isAllowedLandingUrl(
                "https://example.com/offer?aff_sub=sg_sheinbr1",
                Arrays.asList("invl.me")));
    }

    @Test
    void readsAffiliateSubAndReplacesClickIdPlaceholder() {
        String landingUrl = "https://invl.me/offer?aff_sub=sg_sheinbr1&aff_sub3={CLICK_ID}";
        assertEquals("sg_sheinbr1", editor.readAffiliateSub(landingUrl));
        assertEquals("https://invl.me/offer?aff_sub=sg_sheinbr1&aff_sub3=click-100",
                editor.replaceClickIdPlaceholder(landingUrl, "{CLICK_ID}", "click-100"));
        assertEquals("https://invl.me/offer?aff_sub=sg_sheinbr1&aff_sub3=",
                editor.replaceClickIdPlaceholder(landingUrl, "{CLICK_ID}", ""));
    }
}
