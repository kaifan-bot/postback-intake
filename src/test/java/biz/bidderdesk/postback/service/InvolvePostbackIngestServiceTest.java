package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.click.service.TiktokClickMatchService;
import biz.bidderdesk.postback.config.PostbackIntakeProperties;
import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.SyncStatus;
import biz.bidderdesk.postback.mapper.InvolveConversionMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InvolvePostbackIngestServiceTest {

    private InvolveConversionMapper involveConversionMapper;
    private InvolvePostbackIngestService ingestService;
    private ApiClient apiClient;

    @BeforeEach
    void setUp() {
        involveConversionMapper = mock(InvolveConversionMapper.class);
        TiktokClickMatchService clickMatchService = mock(TiktokClickMatchService.class);
        SheinConversionReversalService reversalService = mock(SheinConversionReversalService.class);
        PostbackIntakeProperties intakeProperties = new PostbackIntakeProperties();
        intakeProperties.setNotifyStatuses(Arrays.asList("Pending", "Approved", "Paid"));
        ingestService = new InvolvePostbackIngestService(
                new InvolvePostbackParameterParser(),
                new InvolveConversionStatusResolver(intakeProperties),
                involveConversionMapper,
                clickMatchService,
                reversalService);
        apiClient = new ApiClient();
        apiClient.setId(1L);
        when(involveConversionMapper.insert(any(InvolveConversion.class))).thenAnswer(invocation -> {
            InvolveConversion conversion = invocation.getArgument(0);
            conversion.setId(11L);
            return 1;
        });
    }

    @Test
    void firstPostbackInsertsNewRowWithEventId() throws Exception {
        when(involveConversionMapper.findByConversionIdAndStatus("conv-100", "Pending")).thenReturn(null);

        InvolveConversion saved = ingestService.ingestInvolve(apiClient, "req-1", pendingParameters("Pending"));

        ArgumentCaptor<InvolveConversion> captor = ArgumentCaptor.forClass(InvolveConversion.class);
        verify(involveConversionMapper).insert(captor.capture());
        assertEquals("conv-100", saved.getConversionId());
        assertEquals("Pending", saved.getStatus());
        assertNotNull(saved.getEventId());
        assertEquals(SyncStatus.pending, saved.getSyncStatus());
        assertEquals(saved.getEventId(), captor.getValue().getEventId());
    }

    @Test
    void sameConversionIdAndStatusDoesNotInsertAgain() throws Exception {
        InvolveConversion existing = new InvolveConversion();
        existing.setId(7L);
        existing.setConversionId("conv-100");
        existing.setStatus("Pending");
        existing.setEventId("event-existing");
        when(involveConversionMapper.findByConversionIdAndStatus("conv-100", "Pending")).thenReturn(existing);

        InvolveConversion saved = ingestService.ingestInvolve(apiClient, "req-2", pendingParameters("Pending"));

        verify(involveConversionMapper, never()).insert(any(InvolveConversion.class));
        assertEquals(7L, saved.getId());
        assertEquals("event-existing", saved.getEventId());
    }

    @Test
    void statusChangeInsertsAnotherRowForSameConversionId() throws Exception {
        when(involveConversionMapper.findByConversionIdAndStatus(anyString(), anyString())).thenReturn(null);

        InvolveConversion pending = ingestService.ingestInvolve(apiClient, "req-1", pendingParameters("Pending"));
        InvolveConversion approved = ingestService.ingestInvolve(apiClient, "req-2", pendingParameters("Approved"));

        verify(involveConversionMapper, org.mockito.Mockito.times(2)).insert(any(InvolveConversion.class));
        assertEquals("conv-100", pending.getConversionId());
        assertEquals("conv-100", approved.getConversionId());
        assertEquals("Pending", pending.getStatus());
        assertEquals("Approved", approved.getStatus());
        assertNotEquals(pending.getEventId(), approved.getEventId());
    }

    private Map<String, String> pendingParameters(String status) {
        Map<String, String> queryParameters = new HashMap<String, String>();
        queryParameters.put("conversion_id", "conv-100");
        queryParameters.put("status", status);
        queryParameters.put("datetime_conversion", "2026-12-17 10:00:00");
        queryParameters.put("payout_local", "68.50");
        queryParameters.put("conversion_currency", "PHP");
        return queryParameters;
    }
}
