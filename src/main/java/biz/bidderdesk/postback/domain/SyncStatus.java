package biz.bidderdesk.postback.domain;

/**
 * 业务 B 的下游同步状态（例如 TikTok 通知）。
 * 与 InvolveConversion.status 不是一回事，后者是 Involve 自己的转化状态文本。
 */
public enum SyncStatus {

    /** 入库：状态允许回传，等待业务 B 通知。 */
    pending,

    /** 业务 B：通知成功。 */
    synced,

    /** 业务 B：已尝试通知但失败。 */
    failed,

    /** 入库或业务 B：不通知（例如状态不允许回传 / 找不到推广）。 */
    skipped
}
