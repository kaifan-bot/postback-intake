package biz.bidderdesk.postback.domain;

import java.math.BigDecimal;

public class ConversionUsdPayoutSummary {

    private BigDecimal usdPayoutTotal;
    private int missingUsdPayoutCount;

    public BigDecimal getUsdPayoutTotal() {
        return usdPayoutTotal;
    }

    public void setUsdPayoutTotal(BigDecimal usdPayoutTotal) {
        this.usdPayoutTotal = usdPayoutTotal;
    }

    public int getMissingUsdPayoutCount() {
        return missingUsdPayoutCount;
    }

    public void setMissingUsdPayoutCount(int missingUsdPayoutCount) {
        this.missingUsdPayoutCount = missingUsdPayoutCount;
    }
}
