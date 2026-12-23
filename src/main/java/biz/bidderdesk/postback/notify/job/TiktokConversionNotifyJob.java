package biz.bidderdesk.postback.notify.job;

import biz.bidderdesk.postback.notify.service.TiktokConversionNotifyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 业务 B 定时入口。与入库、原始日志上传 OSS 任务隔离。
 */
@Component
public class TiktokConversionNotifyJob {

    private static final Logger LOGGER = LoggerFactory.getLogger(TiktokConversionNotifyJob.class);

    private final TiktokConversionNotifyService tiktokConversionNotifyService;

    public TiktokConversionNotifyJob(TiktokConversionNotifyService tiktokConversionNotifyService) {
        this.tiktokConversionNotifyService = tiktokConversionNotifyService;
    }

    @Scheduled(fixedDelayString = "${postback.notify.scan-interval-milliseconds:600000}")
    public void executeNotifyRound() {
        long startedAt = System.currentTimeMillis();
        LOGGER.info("tiktok conversion notify job start");
        try {
            tiktokConversionNotifyService.runNotifyRound();
        } catch (Exception exception) {
            LOGGER.error("tiktok conversion notify job failed", exception);
        } finally {
            LOGGER.info("tiktok conversion notify job end elapsedMilliseconds={}",
                    System.currentTimeMillis() - startedAt);
        }
    }
}
