package biz.bidderdesk.postback.click.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClientIpAddressResolverTest {

    private final ClientIpAddressResolver resolver = new ClientIpAddressResolver();

    @Test
    void prefersFirstPublicForwardedAddress() {
        assertEquals("203.0.113.10",
                resolver.resolvePublicClientIpAddress("10.0.0.8, 203.0.113.10", null, "127.0.0.1"));
    }

    @Test
    void returnsNullWhenOnlyPrivateAddressesExist() {
        assertNull(resolver.resolvePublicClientIpAddress("192.168.1.8", "10.0.0.2", "127.0.0.1"));
    }
}
