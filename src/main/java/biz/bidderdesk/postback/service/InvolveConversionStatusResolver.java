package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.config.PostbackIntakeProperties;
import biz.bidderdesk.postback.domain.SyncErrorCode;
import biz.bidderdesk.postback.domain.SyncStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 按 Involve 转化状态判断是否可计费、是否允许回传，以及入库后的同步队列状态。
 */
@Component
public class InvolveConversionStatusResolver {

    private final PostbackIntakeProperties postbackIntakeProperties;

    public InvolveConversionStatusResolver(PostbackIntakeProperties postbackIntakeProperties) {
        this.postbackIntakeProperties = postbackIntakeProperties;
    }

    public boolean isBillable(String involveStatus) {
        return containsIgnoreCase(postbackIntakeProperties.getBillableStatuses(), involveStatus);
    }

    public boolean isNotifyEligible(String involveStatus) {
        return containsIgnoreCase(postbackIntakeProperties.getNotifyStatuses(), involveStatus);
    }

    public SyncStatus resolveSyncStatus(String involveStatus) {
        if (isNotifyEligible(involveStatus)) {
            return SyncStatus.pending;
        }
        return SyncStatus.skipped;
    }

    /**
     * pending → null（等待业务 B）；
     * skipped → {@link SyncErrorCode#not_required}。
     */
    public SyncErrorCode resolveSyncError(String involveStatus) {
        if (isNotifyEligible(involveStatus)) {
            return null;
        }
        return SyncErrorCode.not_required;
    }

    private boolean containsIgnoreCase(List<String> configuredStatuses, String involveStatus) {
        if (!StringUtils.hasText(involveStatus) || configuredStatuses == null) {
            return false;
        }
        for (String configuredStatus : configuredStatuses) {
            if (involveStatus.equalsIgnoreCase(configuredStatus)) {
                return true;
            }
        }
        return false;
    }
}
