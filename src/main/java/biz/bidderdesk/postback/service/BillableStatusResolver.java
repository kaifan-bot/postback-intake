package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.config.PostbackIntakeProperties;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class BillableStatusResolver {

    private final PostbackIntakeProperties postbackIntakeProperties;

    public BillableStatusResolver(PostbackIntakeProperties postbackIntakeProperties) {
        this.postbackIntakeProperties = postbackIntakeProperties;
    }

    public boolean isBillable(String involveStatus) {
        if (!StringUtils.hasText(involveStatus)) {
            return false;
        }
        for (String billableStatus : postbackIntakeProperties.getBillableStatuses()) {
            if (involveStatus.equalsIgnoreCase(billableStatus)) {
                return true;
            }
        }
        return false;
    }

    public SyncStatus resolveSyncStatus(String involveStatus) {
        if (isBillable(involveStatus)) {
            return SyncStatus.pending;
        }
        return SyncStatus.skipped;
    }

    /**
     * pending → null（等待业务 B）；
     * skipped → {@link SyncErrorCode#not_required}。
     */
    public SyncErrorCode resolveSyncError(String involveStatus) {
        if (isBillable(involveStatus)) {
            return null;
        }
        return SyncErrorCode.not_required;
    }
}
