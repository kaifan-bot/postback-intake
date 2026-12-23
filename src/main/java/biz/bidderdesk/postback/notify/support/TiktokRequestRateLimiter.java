package biz.bidderdesk.postback.notify.support;

import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import org.springframework.stereotype.Component;

/**
 * TikTok 出站请求的令牌桶限流，HTTP 429 后进入冷却窗口。
 * 仅业务 B 使用，入库路径不要用。
 */
@Component
public class TiktokRequestRateLimiter {

    private final TiktokNotifyProperties tiktokNotifyProperties;

    private double availableTokens;
    private long lastRefillEpochMilliseconds;
    private volatile long cooldownUntilEpochMilliseconds;

    public TiktokRequestRateLimiter(TiktokNotifyProperties tiktokNotifyProperties) {
        this.tiktokNotifyProperties = tiktokNotifyProperties;
        double maxRequestsPerSecond = Math.max(0.1D, tiktokNotifyProperties.getTiktok().getMaxRequestsPerSecond());
        this.availableTokens = maxRequestsPerSecond;
        this.lastRefillEpochMilliseconds = System.currentTimeMillis();
        this.cooldownUntilEpochMilliseconds = 0L;
    }

    public boolean isInCooldown() {
        return System.currentTimeMillis() < cooldownUntilEpochMilliseconds;
    }

    public void enterCooldown(Long retryAfterMilliseconds) {
        long cooldownMilliseconds = tiktokNotifyProperties.getTiktok().getCooldownMilliseconds();
        if (retryAfterMilliseconds != null && retryAfterMilliseconds > 0L) {
            cooldownMilliseconds = retryAfterMilliseconds;
        }
        cooldownUntilEpochMilliseconds = System.currentTimeMillis() + cooldownMilliseconds;
    }

    /**
     * 等到拿到一个令牌。
     *
     * @return 处于冷却中时返回 false（调用方应停止当前这一轮）
     */
    public boolean tryAcquireOrWait() throws InterruptedException {
        while (true) {
            long sleepMilliseconds;
            synchronized (this) {
                if (isInCooldown()) {
                    return false;
                }
                refillLocked();
                if (availableTokens >= 1.0D) {
                    availableTokens -= 1.0D;
                    return true;
                }
                double maxRequestsPerSecond = Math.max(0.1D,
                        tiktokNotifyProperties.getTiktok().getMaxRequestsPerSecond());
                sleepMilliseconds = Math.max(1L,
                        (long) Math.ceil((1.0D - availableTokens) * 1000.0D / maxRequestsPerSecond));
            }
            Thread.sleep(Math.min(sleepMilliseconds, 200L));
        }
    }

    private void refillLocked() {
        long now = System.currentTimeMillis();
        double maxRequestsPerSecond = Math.max(0.1D, tiktokNotifyProperties.getTiktok().getMaxRequestsPerSecond());
        double elapsedSeconds = (now - lastRefillEpochMilliseconds) / 1000.0D;
        if (elapsedSeconds <= 0.0D) {
            return;
        }
        availableTokens = Math.min(maxRequestsPerSecond, availableTokens + elapsedSeconds * maxRequestsPerSecond);
        lastRefillEpochMilliseconds = now;
    }
}
