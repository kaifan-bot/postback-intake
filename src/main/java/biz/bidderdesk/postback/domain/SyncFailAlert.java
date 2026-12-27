package biz.bidderdesk.postback.domain;

import java.time.Instant;

public class SyncFailAlert {

    private SyncFailReason syncFailReason;
    private int failedConversionCount;
    private Instant firstConversionAt;
    private Instant lastConversionAt;
    private String hint;

    public SyncFailReason getSyncFailReason() {
        return syncFailReason;
    }

    public void setSyncFailReason(SyncFailReason syncFailReason) {
        this.syncFailReason = syncFailReason;
    }

    public int getFailedConversionCount() {
        return failedConversionCount;
    }

    public void setFailedConversionCount(int failedConversionCount) {
        this.failedConversionCount = failedConversionCount;
    }

    public Instant getFirstConversionAt() {
        return firstConversionAt;
    }

    public void setFirstConversionAt(Instant firstConversionAt) {
        this.firstConversionAt = firstConversionAt;
    }

    public Instant getLastConversionAt() {
        return lastConversionAt;
    }

    public void setLastConversionAt(Instant lastConversionAt) {
        this.lastConversionAt = lastConversionAt;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }
}
