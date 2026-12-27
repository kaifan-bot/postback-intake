package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.PromotionNotConfiguredAlert;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PromotionNotConfiguredAlertService {

    private final ConversionRecordStoreRegistry conversionRecordStoreRegistry;
    private final TiktokNotifyProperties tiktokNotifyProperties;

    public PromotionNotConfiguredAlertService(ConversionRecordStoreRegistry conversionRecordStoreRegistry,
                                              TiktokNotifyProperties tiktokNotifyProperties) {
        this.conversionRecordStoreRegistry = conversionRecordStoreRegistry;
        this.tiktokNotifyProperties = tiktokNotifyProperties;
    }

    public List<PromotionNotConfiguredAlert> listRecentAlerts() {
        Instant lookbackStart = Instant.now().minus(tiktokNotifyProperties.getLookbackDays(), ChronoUnit.DAYS);
        Map<String, PromotionNotConfiguredAlert> alertsByChannelUser =
                new LinkedHashMap<String, PromotionNotConfiguredAlert>();
        for (ConversionRecordStore conversionRecordStore : conversionRecordStoreRegistry.listStores()) {
            List<PromotionNotConfiguredAlert> platformAlerts =
                    conversionRecordStore.findPromotionNotConfiguredAlerts(lookbackStart);
            if (platformAlerts == null) {
                continue;
            }
            for (PromotionNotConfiguredAlert platformAlert : platformAlerts) {
                mergeAlert(alertsByChannelUser, platformAlert);
            }
        }
        if (alertsByChannelUser.isEmpty()) {
            return Collections.emptyList();
        }
        List<PromotionNotConfiguredAlert> alerts = new ArrayList<PromotionNotConfiguredAlert>(alertsByChannelUser.values());
        for (PromotionNotConfiguredAlert alert : alerts) {
            alert.setHint("channel_user=" + alert.getChannelUser()
                    + " 最近 " + tiktokNotifyProperties.getLookbackDays()
                    + " 天有 " + alert.getSkippedConversionCount()
                    + " 条 PB 因未配置推广被跳过。添加并启用这条 TikTok Ads 推广后，这些记录会重新进入待发送。");
        }
        return alerts;
    }

    private void mergeAlert(Map<String, PromotionNotConfiguredAlert> alertsByChannelUser,
                            PromotionNotConfiguredAlert platformAlert) {
        if (platformAlert == null || !StringUtils.hasText(platformAlert.getChannelUser())) {
            return;
        }
        String channelUser = platformAlert.getChannelUser().trim();
        PromotionNotConfiguredAlert existing = alertsByChannelUser.get(channelUser);
        if (existing == null) {
            alertsByChannelUser.put(channelUser, platformAlert);
            return;
        }
        existing.setSkippedConversionCount(
                existing.getSkippedConversionCount() + platformAlert.getSkippedConversionCount());
        if (platformAlert.getFirstConversionAt() != null
                && (existing.getFirstConversionAt() == null
                || platformAlert.getFirstConversionAt().isBefore(existing.getFirstConversionAt()))) {
            existing.setFirstConversionAt(platformAlert.getFirstConversionAt());
        }
        if (platformAlert.getLastConversionAt() != null
                && (existing.getLastConversionAt() == null
                || platformAlert.getLastConversionAt().isAfter(existing.getLastConversionAt()))) {
            existing.setLastConversionAt(platformAlert.getLastConversionAt());
        }
    }
}
