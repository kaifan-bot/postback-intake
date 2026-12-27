package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.PromotionMissingOfferIdAlert;
import biz.bidderdesk.postback.domain.PromotionNotConfiguredAlert;
import biz.bidderdesk.postback.domain.SyncFailAlert;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import biz.bidderdesk.postback.web.dto.AdminOption;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminAlertService {

    private final ConversionRecordStoreRegistry conversionRecordStoreRegistry;
    private final TiktokNotifyProperties tiktokNotifyProperties;
    private final PromotionNotConfiguredAlertService promotionNotConfiguredAlertService;
    private final PromotionMissingOfferIdAlertService promotionMissingOfferIdAlertService;
    private final AdminOptionCatalogService adminOptionCatalogService;

    public AdminAlertService(ConversionRecordStoreRegistry conversionRecordStoreRegistry,
                             TiktokNotifyProperties tiktokNotifyProperties,
                             PromotionNotConfiguredAlertService promotionNotConfiguredAlertService,
                             PromotionMissingOfferIdAlertService promotionMissingOfferIdAlertService,
                             AdminOptionCatalogService adminOptionCatalogService) {
        this.conversionRecordStoreRegistry = conversionRecordStoreRegistry;
        this.tiktokNotifyProperties = tiktokNotifyProperties;
        this.promotionNotConfiguredAlertService = promotionNotConfiguredAlertService;
        this.promotionMissingOfferIdAlertService = promotionMissingOfferIdAlertService;
        this.adminOptionCatalogService = adminOptionCatalogService;
    }

    public Map<String, Object> listAlerts() {
        List<PromotionNotConfiguredAlert> promotionAlerts = promotionNotConfiguredAlertService.listRecentAlerts();
        List<PromotionMissingOfferIdAlert> missingOfferIdAlerts = promotionMissingOfferIdAlertService.listAlerts();
        Instant lookbackStart = Instant.now().minus(tiktokNotifyProperties.getLookbackDays(), ChronoUnit.DAYS);
        List<SyncFailAlert> failAlerts = listSyncFailAlerts(lookbackStart);
        Map<String, String> failReasonHints = hintByValue("syncFailReasons");
        for (SyncFailAlert failAlert : failAlerts) {
            String reasonValue = failAlert.getSyncFailReason() == null
                    ? ""
                    : failAlert.getSyncFailReason().name();
            String reasonHint = failReasonHints.containsKey(reasonValue)
                    ? failReasonHints.get(reasonValue)
                    : "失败原因未记录。";
            failAlert.setHint(reasonHint + " 最近 "
                    + tiktokNotifyProperties.getLookbackDays()
                    + " 天有 " + failAlert.getFailedConversionCount()
                    + " 条发送失败。");
        }

        Map<String, Object> body = new HashMap<String, Object>();
        body.put("lookbackDays", tiktokNotifyProperties.getLookbackDays());
        body.put("promotionNotConfiguredAlerts", promotionAlerts);
        body.put("promotionMissingOfferIdAlerts", missingOfferIdAlerts);
        body.put("syncFailAlerts", failAlerts);
        if (!missingOfferIdAlerts.isEmpty()) {
            body.put("hint", "有推广记录还没有 offer_id。先补上 Involve 的 offer_id，方便核对这条推广对应哪个 offer。");
        } else if (failAlerts.isEmpty()) {
            body.put("hint", "大多数 PB 不是 TikTok Ads 推广，只入库不发送。最近没有发送失败的记录。");
        } else {
            body.put("hint", "发送失败的记录请按失败原因处理。未配置推广的 PB 只入库，不作为预警。");
        }
        return body;
    }

    private List<SyncFailAlert> listSyncFailAlerts(Instant lookbackStart) {
        Map<String, SyncFailAlert> alertsByReason = new HashMap<String, SyncFailAlert>();
        for (ConversionRecordStore conversionRecordStore : conversionRecordStoreRegistry.listStores()) {
            List<SyncFailAlert> platformAlerts = conversionRecordStore.findSyncFailAlerts(lookbackStart);
            if (platformAlerts == null) {
                continue;
            }
            for (SyncFailAlert platformAlert : platformAlerts) {
                mergeFailAlert(alertsByReason, platformAlert);
            }
        }
        if (alertsByReason.isEmpty()) {
            return Collections.emptyList();
        }
        return new java.util.ArrayList<SyncFailAlert>(alertsByReason.values());
    }

    private void mergeFailAlert(Map<String, SyncFailAlert> alertsByReason, SyncFailAlert platformAlert) {
        if (platformAlert == null) {
            return;
        }
        String reasonKey = platformAlert.getSyncFailReason() == null
                ? ""
                : platformAlert.getSyncFailReason().name();
        SyncFailAlert existing = alertsByReason.get(reasonKey);
        if (existing == null) {
            alertsByReason.put(reasonKey, platformAlert);
            return;
        }
        existing.setFailedConversionCount(
                existing.getFailedConversionCount() + platformAlert.getFailedConversionCount());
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

    private Map<String, String> hintByValue(String optionGroup) {
        Map<String, String> hints = new HashMap<String, String>();
        List<AdminOption> options = adminOptionCatalogService.listOptions().get(optionGroup);
        if (options == null) {
            return hints;
        }
        for (AdminOption option : options) {
            hints.put(option.getValue(), option.getHint());
        }
        return hints;
    }
}
