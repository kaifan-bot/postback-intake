package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.config.AdminApiProperties;
import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.mapper.ApiClientMapper;
import biz.bidderdesk.postback.web.dto.ApiClientView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiClientAdminServiceTest {

    private ApiClientMapper apiClientMapper;
    private ApiClientAdminService apiClientAdminService;

    @BeforeEach
    void setUp() {
        apiClientMapper = mock(ApiClientMapper.class);
        AdminApiProperties properties = new AdminApiProperties();
        properties.setPublicBaseUrl("https://track.bidderdesk.com");
        apiClientAdminService = new ApiClientAdminService(apiClientMapper, properties);
    }

    @Test
    void createInvolveClientReturnsFullKeyAndPostbackUrlOnce() {
        ApiClientView view = apiClientAdminService.createClient("involve_postback");

        ArgumentCaptor<ApiClient> captor = ArgumentCaptor.forClass(ApiClient.class);
        verify(apiClientMapper).insert(captor.capture());
        assertNotNull(view.getAccessKey());
        assertEquals(32, view.getAccessKey().length());
        assertTrue(view.getPostbackUrl().contains("access_key=" + view.getAccessKey()));
        assertTrue(view.getPostbackUrl().contains("conversion_id={conversion_id}"));
        assertTrue(view.getPostbackUrl().contains("payout_local={payout_local}"));
        assertTrue(view.getPostbackUrl().contains("sale_amount_local={sale_amount_local}"));
        assertTrue(view.getPostbackUrl().contains("conversion_currency={conversion_currency}"));
        assertEquals("involve_postback", captor.getValue().getChannel());
    }

    @Test
    void listClientsKeepsAccessKeyMasked() {
        ApiClient apiClient = existingClient();
        when(apiClientMapper.findAll()).thenReturn(java.util.Collections.singletonList(apiClient));

        ApiClientView view = apiClientAdminService.listClients().get(0);

        assertEquals("****cdef", view.getAccessKeyMasked());
        assertNull(view.getAccessKey());
        assertNull(view.getPostbackUrl());
    }

    @Test
    void findClientReturnsFullKeyAndPostbackUrl() {
        when(apiClientMapper.findById(2L)).thenReturn(existingClient());

        ApiClientView view = apiClientAdminService.findClient(2L);

        assertEquals("0123456789abcdef0123456789abcdef", view.getAccessKey());
        assertTrue(view.getPostbackUrl().contains("access_key=0123456789abcdef0123456789abcdef"));
        assertTrue(view.getPostbackUrl().contains("payout_local={payout_local}"));
    }

    private ApiClient existingClient() {
        ApiClient apiClient = new ApiClient();
        apiClient.setId(2L);
        apiClient.setAccessKey("0123456789abcdef0123456789abcdef");
        apiClient.setChannel("involve_postback");
        return apiClient;
    }
}
