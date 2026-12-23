package biz.bidderdesk.postback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "postback.intake")
public class PostbackIntakeProperties {

    /**
     * 视为可计费、后续可以同步的 Involve 转化状态。
     */
    private List<String> billableStatuses = new ArrayList<String>();

    public List<String> getBillableStatuses() {
        return billableStatuses;
    }

    public void setBillableStatuses(List<String> billableStatuses) {
        this.billableStatuses = billableStatuses;
    }
}
