package biz.bidderdesk.postback.web.dto;

import biz.bidderdesk.postback.domain.InvolveConversion;

import java.math.BigDecimal;
import java.util.List;

public class ConversionPageResponse {

    private int totalCount;
    private int pageNumber;
    private int pageSize;
    private BigDecimal usdPayoutTotal;
    private int missingUsdPayoutCount;
    private List<InvolveConversion> conversions;

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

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

    public List<InvolveConversion> getConversions() {
        return conversions;
    }

    public void setConversions(List<InvolveConversion> conversions) {
        this.conversions = conversions;
    }
}
