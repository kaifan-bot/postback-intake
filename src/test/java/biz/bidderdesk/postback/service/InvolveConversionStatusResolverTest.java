package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.config.PostbackIntakeProperties;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InvolveConversionStatusResolverTest {

    private InvolveConversionStatusResolver resolver;

    @BeforeEach
    void setUp() {
        PostbackIntakeProperties properties = new PostbackIntakeProperties();
        properties.setBillableStatuses(Arrays.asList("Approved", "Paid"));
        properties.setNotifyStatuses(Arrays.asList("Pending", "Approved", "Paid"));
        resolver = new InvolveConversionStatusResolver(properties);
    }

    @Test
    void pendingIsNotifyEligibleButNotBillable() {
        assertTrue(resolver.isNotifyEligible("Pending"));
        assertFalse(resolver.isBillable("Pending"));
        assertEquals(SyncStatus.pending, resolver.resolveSyncStatus("Pending"));
        assertNull(resolver.resolveSyncError("Pending"));
    }

    @Test
    void approvedIsBothBillableAndNotifyEligible() {
        assertTrue(resolver.isNotifyEligible("Approved"));
        assertTrue(resolver.isBillable("approved"));
        assertEquals(SyncStatus.pending, resolver.resolveSyncStatus("Approved"));
    }

    @Test
    void rejectedIsSkippedForNotify() {
        assertFalse(resolver.isNotifyEligible("Rejected"));
        assertFalse(resolver.isBillable("Rejected"));
        assertEquals(SyncStatus.skipped, resolver.resolveSyncStatus("Rejected"));
        assertEquals(SyncErrorCode.not_required, resolver.resolveSyncError("Rejected"));
    }
}
