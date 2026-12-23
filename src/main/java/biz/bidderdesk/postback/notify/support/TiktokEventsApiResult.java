package biz.bidderdesk.postback.notify.support;

public class TiktokEventsApiResult {

    public enum Outcome {
        SUCCESS,
        RATE_LIMITED,
        FAILED
    }

    private final Outcome outcome;
    private final int httpStatusCode;
    private final String responseBody;
    private final Long retryAfterMilliseconds;

    private TiktokEventsApiResult(Outcome outcome,
                                  int httpStatusCode,
                                  String responseBody,
                                  Long retryAfterMilliseconds) {
        this.outcome = outcome;
        this.httpStatusCode = httpStatusCode;
        this.responseBody = responseBody;
        this.retryAfterMilliseconds = retryAfterMilliseconds;
    }

    public static TiktokEventsApiResult success(int httpStatusCode, String responseBody) {
        return new TiktokEventsApiResult(Outcome.SUCCESS, httpStatusCode, responseBody, null);
    }

    public static TiktokEventsApiResult rateLimited(int httpStatusCode,
                                                    String responseBody,
                                                    Long retryAfterMilliseconds) {
        return new TiktokEventsApiResult(Outcome.RATE_LIMITED, httpStatusCode, responseBody, retryAfterMilliseconds);
    }

    public static TiktokEventsApiResult failed(int httpStatusCode, String responseBody) {
        return new TiktokEventsApiResult(Outcome.FAILED, httpStatusCode, responseBody, null);
    }

    public Outcome getOutcome() {
        return outcome;
    }

    public int getHttpStatusCode() {
        return httpStatusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }

    public Long getRetryAfterMilliseconds() {
        return retryAfterMilliseconds;
    }
}
