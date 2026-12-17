package biz.bidderdesk.postback.web.dto;

public class PostbackIngestResponse {

    private final String requestId;
    private final String conversionId;
    private final String result;

    public PostbackIngestResponse(String requestId, String conversionId, String result) {
        this.requestId = requestId;
        this.conversionId = conversionId;
        this.result = result;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getConversionId() {
        return conversionId;
    }

    public String getResult() {
        return result;
    }
}
