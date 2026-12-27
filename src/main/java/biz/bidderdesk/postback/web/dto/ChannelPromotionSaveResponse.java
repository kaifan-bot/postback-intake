package biz.bidderdesk.postback.web.dto;

public class ChannelPromotionSaveResponse {

    private boolean created;
    private String channelUser;
    private int requeuedConversionCount;
    private int waitingConversionCount;
    private String hint;
    private String tiktokLandingUrl;

    public boolean isCreated() {
        return created;
    }

    public void setCreated(boolean created) {
        this.created = created;
    }

    public String getChannelUser() {
        return channelUser;
    }

    public void setChannelUser(String channelUser) {
        this.channelUser = channelUser;
    }

    public int getRequeuedConversionCount() {
        return requeuedConversionCount;
    }

    public void setRequeuedConversionCount(int requeuedConversionCount) {
        this.requeuedConversionCount = requeuedConversionCount;
    }

    public int getWaitingConversionCount() {
        return waitingConversionCount;
    }

    public void setWaitingConversionCount(int waitingConversionCount) {
        this.waitingConversionCount = waitingConversionCount;
    }

    public String getHint() {
        return hint;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    public String getTiktokLandingUrl() {
        return tiktokLandingUrl;
    }

    public void setTiktokLandingUrl(String tiktokLandingUrl) {
        this.tiktokLandingUrl = tiktokLandingUrl;
    }
}
