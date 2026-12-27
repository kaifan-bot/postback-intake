package biz.bidderdesk.postback.service;

public class PostbackIngestResult {

    private final String conversionId;

    public PostbackIngestResult(String conversionId) {
        this.conversionId = conversionId;
    }

    public String getConversionId() {
        return conversionId;
    }
}
