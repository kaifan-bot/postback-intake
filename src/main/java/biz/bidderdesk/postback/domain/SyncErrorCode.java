package biz.bidderdesk.postback.domain;

/**
 * 存在 {@code sync_error} 里的下游同步结果码。
 * 与 Involve 的 {@code status} 文本不是一回事。
 * <p>
 * 仍在等待业务 B（{@link SyncStatus#pending}）时，这个字段保持 {@code null}。
 */
public enum SyncErrorCode {

    /**
     * 业务 B：通知正常成功。不要把这一列留空。
     */
    none,

    /**
     * 不需要通知（例如 Involve 状态不允许回传）。入库跳过时写入。
     */
    not_required,

    /**
     * 业务 B：已尝试通知但失败。
     */
    failed
}
