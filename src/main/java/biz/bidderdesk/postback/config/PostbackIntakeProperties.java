package biz.bidderdesk.postback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "postback.intake")
public class PostbackIntakeProperties {

    /**
     * Involve conversion statuses that are considered billable and may sync later.
     */
    private List<String> billableStatuses = new ArrayList<String>();

    public List<String> getBillableStatuses() {
        return billableStatuses;
    }

    public void setBillableStatuses(List<String> billableStatuses) {
        this.billableStatuses = billableStatuses;
    }
}
