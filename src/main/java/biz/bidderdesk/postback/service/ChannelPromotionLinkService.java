package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.config.AdminApiProperties;
import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import biz.bidderdesk.postback.notify.config.TiktokNotifyProperties;
import biz.bidderdesk.postback.notify.service.PromotionAffiliateFieldResolver;
import biz.bidderdesk.postback.notify.service.TiktokConversionNotifyService;
import biz.bidderdesk.postback.web.dto.ChannelPromotionSaveResponse;
import biz.bidderdesk.postback.web.dto.ChannelPromotionView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 保存推广配置。启用 TikTok Ads 推广后，把因未配置而跳过的 PB 重新放回待发送。
 */
@Service
public class ChannelPromotionLinkService {

    public static final String PROMOTION_STATUS_DISABLED = "disabled";
    public static final String MEANING_CAMPAIGN_INFO = "campaign_info";
    public static final String MEANING_DEVICE_ADVERTISING_ID = "device_advertising_id";
    public static final String MEANING_UNUSED = "unused";
    public static final String FINAL_ADVERTISER_SHOPEE = "shopee";
    public static final String FINAL_ADVERTISER_SHEIN = "shein";
    public static final String FINAL_ADVERTISER_TIKTOK_SHOP = "tiktok_shop";

    private static final Set<String> ALLOWED_AFFILIATE_SUB_MEANINGS = new HashSet<String>(Arrays.asList(
            MEANING_UNUSED,
            PromotionAffiliateFieldResolver.MEANING_CLICK_ID,
            PromotionAffiliateFieldResolver.MEANING_TIKTOK_CLICK_ID,
            MEANING_CAMPAIGN_INFO,
            MEANING_DEVICE_ADVERTISING_ID
    ));
    private static final Set<String> ALLOWED_FINAL_ADVERTISERS = new HashSet<String>(Arrays.asList(
            FINAL_ADVERTISER_SHOPEE,
            FINAL_ADVERTISER_SHEIN,
            FINAL_ADVERTISER_TIKTOK_SHOP
    ));

    private final ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper;
    private final ConversionRecordStoreRegistry conversionRecordStoreRegistry;
    private final TiktokNotifyProperties tiktokNotifyProperties;
    private final AdminApiProperties adminApiProperties;

    public ChannelPromotionLinkService(ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper,
                                       ConversionRecordStoreRegistry conversionRecordStoreRegistry,
                                       TiktokNotifyProperties tiktokNotifyProperties,
                                       AdminApiProperties adminApiProperties) {
        this.channelPromotionLinkRecordMapper = channelPromotionLinkRecordMapper;
        this.conversionRecordStoreRegistry = conversionRecordStoreRegistry;
        this.tiktokNotifyProperties = tiktokNotifyProperties;
        this.adminApiProperties = adminApiProperties;
    }

    public List<ChannelPromotionView> listPromotions() {
        List<ChannelPromotionLinkRecord> records = channelPromotionLinkRecordMapper.findAll();
        List<ChannelPromotionView> views = new ArrayList<ChannelPromotionView>();
        if (records == null) {
            return views;
        }
        for (ChannelPromotionLinkRecord record : records) {
            views.add(toView(record));
        }
        return views;
    }

    public ChannelPromotionView findByChannelUser(String channelUser) {
        if (!StringUtils.hasText(channelUser)) {
            throw new IllegalArgumentException("channel_user 不能为空");
        }
        ChannelPromotionLinkRecord record = channelPromotionLinkRecordMapper.findByChannelUser(channelUser.trim());
        if (record == null) {
            throw new IllegalArgumentException("找不到这条推广");
        }
        return toView(record);
    }

    @Transactional
    public ChannelPromotionSaveResponse save(ChannelPromotionLinkRecord promotionLinkRecord) {
        validate(promotionLinkRecord);

        Instant now = Instant.now();
        String channelUser = promotionLinkRecord.getChannelUser().trim();
        promotionLinkRecord.setChannelUser(channelUser);
        promotionLinkRecord.setOfferId(trimToNull(promotionLinkRecord.getOfferId()));
        promotionLinkRecord.setFinalAdvertiser(trimToNull(promotionLinkRecord.getFinalAdvertiser()));
        promotionLinkRecord.setUpdatedAt(now);
        normalizeMeanings(promotionLinkRecord);

        ChannelPromotionLinkRecord existing = channelPromotionLinkRecordMapper.findByChannelUser(channelUser);
        boolean created = existing == null;
        if (created) {
            promotionLinkRecord.setCreatedAt(now);
            channelPromotionLinkRecordMapper.insert(promotionLinkRecord);
        } else {
            promotionLinkRecord.setId(existing.getId());
            promotionLinkRecord.setCreatedAt(existing.getCreatedAt());
            if (!StringUtils.hasText(promotionLinkRecord.getTiktokAccessToken())) {
                promotionLinkRecord.setTiktokAccessToken(existing.getTiktokAccessToken());
            }
            channelPromotionLinkRecordMapper.updateByChannelUser(promotionLinkRecord);
        }

        Instant lookbackStart = now.minus(tiktokNotifyProperties.getLookbackDays(), ChronoUnit.DAYS);
        int waitingCount = countPromotionNotConfigured(channelUser, lookbackStart);
        int requeuedCount = 0;
        String hint;
        if (isActiveTiktokPromotion(promotionLinkRecord)) {
            requeuedCount = requeuePromotionNotConfigured(channelUser, lookbackStart, now);
            waitingCount = countPromotionNotConfigured(channelUser, lookbackStart);
            if (requeuedCount > 0) {
                hint = "推广已保存。已将 " + requeuedCount
                        + " 条因未配置推广而跳过的 PB 重新放入待发送，下一轮通知任务会发给 TikTok。";
            } else {
                hint = "推广已保存。最近 "
                        + tiktokNotifyProperties.getLookbackDays()
                        + " 天没有因未配置该推广而跳过的 PB。";
            }
        } else if (waitingCount > 0) {
            hint = "推广已保存，但当前不是启用中的 TikTok Ads 推广。仍有 "
                    + waitingCount
                    + " 条 PB 因未配置推广被跳过，启用 TikTok Ads 推广后才会重新发送。";
        } else {
            hint = "推广已保存。当前不是启用中的 TikTok Ads 推广，不会向 TikTok 发送转化。";
        }

        ChannelPromotionSaveResponse response = new ChannelPromotionSaveResponse();
        response.setCreated(created);
        response.setChannelUser(channelUser);
        response.setRequeuedConversionCount(requeuedCount);
        response.setWaitingConversionCount(waitingCount);
        response.setHint(hint);
        response.setTiktokLandingUrl(buildTiktokLandingUrl(promotionLinkRecord));
        return response;
    }

    private void validate(ChannelPromotionLinkRecord promotionLinkRecord) {
        if (promotionLinkRecord == null || !StringUtils.hasText(promotionLinkRecord.getChannelUser())) {
            throw new IllegalArgumentException("channel_user 不能为空");
        }
        if (!TiktokConversionNotifyService.TRAFFIC_TYPE_TIKTOK_ADS.equals(promotionLinkRecord.getTrafficType())) {
            throw new IllegalArgumentException("推广平台只能选择 TikTok Ads");
        }
        if (!TiktokConversionNotifyService.PROMOTION_STATUS_ACTIVE.equals(promotionLinkRecord.getStatus())
                && !PROMOTION_STATUS_DISABLED.equals(promotionLinkRecord.getStatus())) {
            throw new IllegalArgumentException("状态只能选择启用或停用");
        }
        if (!StringUtils.hasText(promotionLinkRecord.getLandingUrlTemplate())) {
            throw new IllegalArgumentException("落地页模板不能为空");
        }
        validateMeaning("aff_sub2", promotionLinkRecord.getAffiliateSub2Meaning());
        validateMeaning("aff_sub3", promotionLinkRecord.getAffiliateSub3Meaning());
        validateMeaning("aff_sub4", promotionLinkRecord.getAffiliateSub4Meaning());
        validateFinalAdvertiser(promotionLinkRecord.getFinalAdvertiser());
        if (TiktokConversionNotifyService.PROMOTION_STATUS_ACTIVE.equals(promotionLinkRecord.getStatus())) {
            if (!StringUtils.hasText(promotionLinkRecord.getTiktokEventSourceId())) {
                throw new IllegalArgumentException("启用 TikTok Ads 推广时必须填写 pixel");
            }
            ChannelPromotionLinkRecord existing = channelPromotionLinkRecordMapper.findByChannelUser(
                    promotionLinkRecord.getChannelUser().trim());
            boolean hasToken = StringUtils.hasText(promotionLinkRecord.getTiktokAccessToken())
                    || (existing != null && StringUtils.hasText(existing.getTiktokAccessToken()));
            if (!hasToken) {
                throw new IllegalArgumentException("启用 TikTok Ads 推广时必须填写这条推广自己的 TikTok token");
            }
        }
    }

    private void validateFinalAdvertiser(String finalAdvertiser) {
        if (!StringUtils.hasText(finalAdvertiser)) {
            throw new IllegalArgumentException("最终广告主不能为空");
        }
        if (!ALLOWED_FINAL_ADVERTISERS.contains(finalAdvertiser.trim())) {
            throw new IllegalArgumentException("最终广告主只能从选项里选择");
        }
    }

    private void validateMeaning(String fieldName, String meaning) {
        String normalized = meaning == null ? "" : meaning.trim();
        if (!ALLOWED_AFFILIATE_SUB_MEANINGS.contains(normalized)) {
            throw new IllegalArgumentException(fieldName + " 含义只能从选项里选择");
        }
    }

    private void normalizeMeanings(ChannelPromotionLinkRecord promotionLinkRecord) {
        promotionLinkRecord.setAffiliateSub2Meaning(normalizeMeaning(promotionLinkRecord.getAffiliateSub2Meaning()));
        promotionLinkRecord.setAffiliateSub3Meaning(normalizeMeaning(promotionLinkRecord.getAffiliateSub3Meaning()));
        promotionLinkRecord.setAffiliateSub4Meaning(normalizeMeaning(promotionLinkRecord.getAffiliateSub4Meaning()));
    }

    private ChannelPromotionView toView(ChannelPromotionLinkRecord record) {
        ChannelPromotionView view = new ChannelPromotionView();
        view.setId(record.getId());
        view.setChannelUser(record.getChannelUser());
        view.setTrafficType(record.getTrafficType());
        view.setStatus(record.getStatus());
        view.setLandingUrlTemplate(record.getLandingUrlTemplate());
        view.setAffiliateSub2Meaning(displayMeaning(record.getAffiliateSub2Meaning()));
        view.setAffiliateSub3Meaning(displayMeaning(record.getAffiliateSub3Meaning()));
        view.setAffiliateSub4Meaning(displayMeaning(record.getAffiliateSub4Meaning()));
        view.setOfferId(record.getOfferId());
        view.setFinalAdvertiser(record.getFinalAdvertiser());
        view.setTiktokAdvertiserId(record.getTiktokAdvertiserId());
        view.setTiktokEventSourceId(record.getTiktokEventSourceId());
        view.setTiktokAccessTokenConfigured(StringUtils.hasText(record.getTiktokAccessToken()));
        view.setRemark(record.getRemark());
        view.setCreatedAt(record.getCreatedAt());
        view.setUpdatedAt(record.getUpdatedAt());
        view.setTiktokLandingUrl(buildTiktokLandingUrl(record));
        if (isActiveTiktokPromotion(record)) {
            view.setHint("把生成的落地页填到 TikTok Ads。启用后，这个 channel_user 的转化才会发给 TikTok。");
        } else {
            view.setHint("当前未启用，不会向 TikTok 发送转化。");
        }
        return view;
    }

    private String buildTiktokLandingUrl(ChannelPromotionLinkRecord record) {
        if (record == null || !StringUtils.hasText(record.getChannelUser())
                || !StringUtils.hasText(record.getLandingUrlTemplate())) {
            return null;
        }
        try {
            return trimTrailingSlash(adminApiProperties.getPublicBaseUrl())
                    + "/click/tiktok?channel_user="
                    + URLEncoder.encode(record.getChannelUser().trim(), "UTF-8")
                    + "&redirect="
                    + URLEncoder.encode(record.getLandingUrlTemplate().trim(), "UTF-8");
        } catch (UnsupportedEncodingException exception) {
            throw new IllegalStateException("无法生成 TikTok 落地页", exception);
        }
    }

    private int countPromotionNotConfigured(String channelUser, Instant lookbackStart) {
        int waitingCount = 0;
        for (ConversionRecordStore conversionRecordStore : conversionRecordStoreRegistry.listStores()) {
            waitingCount += conversionRecordStore.countPromotionNotConfigured(channelUser, lookbackStart);
        }
        return waitingCount;
    }

    private int requeuePromotionNotConfigured(String channelUser, Instant lookbackStart, Instant now) {
        int requeuedCount = 0;
        for (ConversionRecordStore conversionRecordStore : conversionRecordStoreRegistry.listStores()) {
            requeuedCount += conversionRecordStore.requeuePromotionNotConfigured(channelUser, lookbackStart, now);
        }
        return requeuedCount;
    }

    private boolean isActiveTiktokPromotion(ChannelPromotionLinkRecord promotionLinkRecord) {
        return TiktokConversionNotifyService.PROMOTION_STATUS_ACTIVE
                .equalsIgnoreCase(promotionLinkRecord.getStatus())
                && TiktokConversionNotifyService.TRAFFIC_TYPE_TIKTOK_ADS
                .equalsIgnoreCase(promotionLinkRecord.getTrafficType());
    }

    private String normalizeMeaning(String value) {
        if (!StringUtils.hasText(value) || MEANING_UNUSED.equals(value.trim())) {
            return null;
        }
        return value.trim();
    }

    private String displayMeaning(String value) {
        return StringUtils.hasText(value) ? value : MEANING_UNUSED;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String trimTrailingSlash(String value) {
        if (!StringUtils.hasText(value)) {
            return "https://track.bidderdesk.com";
        }
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
