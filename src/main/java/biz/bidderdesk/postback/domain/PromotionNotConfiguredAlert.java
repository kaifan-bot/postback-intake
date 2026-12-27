package biz.bidderdesk.postback.domain;

import java.time.Instant;

public class PromotionNotConfiguredAlert {

    private String channelUser;
    private int skippedConversionCount;
    private Instant firstConversionAt;
    private Instant lastConversionAt;
    private String hint;

    public String getChannelUser() {
        return channelUser;
    }

    public void setChannelUser(String channelUser) {
        this.channelUser = channelUser;
    }

    public int getSkippedConversionCount() {
        return skippedConversionCount;
    }

    public void setSkippedConversionCount(int skippedConversionCount) {
        this.skippedConversionCount = skippedConversionCount;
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
