package biz.bidderdesk.postback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "postback.intake")
public class PostbackIntakeProperties {

    /**
     * 视为可计费的 Involve 转化状态。佣金确认用，不决定是否回传 TikTok。
     */
    private List<String> billableStatuses = new ArrayList<String>();

    /**
     * 允许回传 TikTok 的 Involve 转化状态。下单后的 Pending 也包含在内。
     */
    private List<String> notifyStatuses = new ArrayList<String>();

    public List<String> getBillableStatuses() {
        return billableStatuses;
    }

    public void setBillableStatuses(List<String> billableStatuses) {
        this.billableStatuses = billableStatuses;
    }

    public List<String> getNotifyStatuses() {
        return notifyStatuses;
    }

    public void setNotifyStatuses(List<String> notifyStatuses) {
        this.notifyStatuses = notifyStatuses;
    }
}
