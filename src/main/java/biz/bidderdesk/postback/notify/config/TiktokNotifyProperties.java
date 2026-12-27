package biz.bidderdesk.postback.notify.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "postback.notify")
public class TiktokNotifyProperties {

    private boolean enabled = true;
    private long scanIntervalMilliseconds = 600000L;
    private int lookbackDays = 7;
    private int batchSize = 500;
    private int maxBatchesPerRun = 20;
    /**
     * 已知的 Shein Involve offer_id。为空时先用 offer_name 识别。
     */
    private List<String> sheinOfferIds = new ArrayList<String>();
    private String sheinOfferNameKeyword = "Shein";
    private TiktokClientProperties tiktok = new TiktokClientProperties();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getScanIntervalMilliseconds() {
        return scanIntervalMilliseconds;
    }

    public void setScanIntervalMilliseconds(long scanIntervalMilliseconds) {
        this.scanIntervalMilliseconds = scanIntervalMilliseconds;
    }

    public int getLookbackDays() {
        return lookbackDays;
    }

    public void setLookbackDays(int lookbackDays) {
        this.lookbackDays = lookbackDays;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
    }

    public int getMaxBatchesPerRun() {
        return maxBatchesPerRun;
    }

    public void setMaxBatchesPerRun(int maxBatchesPerRun) {
        this.maxBatchesPerRun = maxBatchesPerRun;
    }

    public List<String> getSheinOfferIds() {
        return sheinOfferIds;
    }

    public void setSheinOfferIds(List<String> sheinOfferIds) {
        this.sheinOfferIds = sheinOfferIds;
    }

    public String getSheinOfferNameKeyword() {
        return sheinOfferNameKeyword;
    }

    public void setSheinOfferNameKeyword(String sheinOfferNameKeyword) {
        this.sheinOfferNameKeyword = sheinOfferNameKeyword;
    }

    public TiktokClientProperties getTiktok() {
        return tiktok;
    }

    public void setTiktok(TiktokClientProperties tiktok) {
        this.tiktok = tiktok;
    }

    public static class TiktokClientProperties {

        private String eventName = "Purchase";
        private String apiBaseUrl = "https://business-api.tiktok.com";
        private String eventTrackPath = "/open_api/v1.3/event/track/";
        private double maxRequestsPerSecond = 25.0D;
        private long cooldownMilliseconds = 60000L;

        public String getEventName() {
            return eventName;
        }

        public void setEventName(String eventName) {
            this.eventName = eventName;
        }

        public String getApiBaseUrl() {
            return apiBaseUrl;
        }

        public void setApiBaseUrl(String apiBaseUrl) {
            this.apiBaseUrl = apiBaseUrl;
        }

        public String getEventTrackPath() {
            return eventTrackPath;
        }

        public void setEventTrackPath(String eventTrackPath) {
            this.eventTrackPath = eventTrackPath;
        }

        public double getMaxRequestsPerSecond() {
            return maxRequestsPerSecond;
        }

        public void setMaxRequestsPerSecond(double maxRequestsPerSecond) {
            this.maxRequestsPerSecond = maxRequestsPerSecond;
        }

        public long getCooldownMilliseconds() {
            return cooldownMilliseconds;
        }

        public void setCooldownMilliseconds(long cooldownMilliseconds) {
            this.cooldownMilliseconds = cooldownMilliseconds;
        }
    }
}
