package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.click.config.TiktokClickProperties;
import biz.bidderdesk.postback.click.support.InvolveLandingUrlEditor;
import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.TiktokAdClick;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import biz.bidderdesk.postback.mapper.TiktokAdClickMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.UUID;

@Service
public class TiktokAdClickRedirectService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TiktokAdClickRedirectService.class);
    private static final int MAXIMUM_USER_AGENT_LENGTH = 1024;

    private final TiktokClickProperties tiktokClickProperties;
    private final InvolveLandingUrlEditor involveLandingUrlEditor;
    private final TiktokAdClickAdmission tiktokAdClickAdmission;
    private final ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper;
    private final TiktokAdClickMapper tiktokAdClickMapper;

    public TiktokAdClickRedirectService(TiktokClickProperties tiktokClickProperties,
                                        InvolveLandingUrlEditor involveLandingUrlEditor,
                                        TiktokAdClickAdmission tiktokAdClickAdmission,
                                        ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper,
                                        TiktokAdClickMapper tiktokAdClickMapper) {
        this.tiktokClickProperties = tiktokClickProperties;
        this.involveLandingUrlEditor = involveLandingUrlEditor;
        this.tiktokAdClickAdmission = tiktokAdClickAdmission;
        this.channelPromotionLinkRecordMapper = channelPromotionLinkRecordMapper;
        this.tiktokAdClickMapper = tiktokAdClickMapper;
    }

    /**
     * @return 要跳转的 Involve 落地页地址；目标地址不允许时返回 null
     */
    public String buildRedirectLocation(String channelUser,
                                        String redirectTarget,
                                        String tiktokClickId,
                                        String clientIpAddress,
                                        String userAgent) {
        if (!involveLandingUrlEditor.isAllowedLandingUrl(
                redirectTarget, tiktokClickProperties.getAllowedLandingHostSuffixes())) {
            LOGGER.warn("tiktok click redirect rejected channelUser={}", channelUser);
            return null;
        }

        String landingAffiliateSub = involveLandingUrlEditor.readAffiliateSub(redirectTarget);
        ChannelPromotionLinkRecord promotionLinkRecord = null;
        if (StringUtils.hasText(channelUser)) {
            promotionLinkRecord = channelPromotionLinkRecordMapper.findByChannelUser(channelUser.trim());
        }

        TiktokAdClickRecordDecision decision = tiktokAdClickAdmission.decide(
                channelUser, tiktokClickId, promotionLinkRecord, landingAffiliateSub);
        String clickIdForLanding = "";
        if (decision == TiktokAdClickRecordDecision.RECORD) {
            clickIdForLanding = recordClick(channelUser, tiktokClickId, clientIpAddress, userAgent);
        } else {
            LOGGER.info("tiktok click not recorded channelUser={} decision={}", channelUser, decision);
        }

        return involveLandingUrlEditor.replaceClickIdPlaceholder(
                redirectTarget.trim(),
                tiktokClickProperties.getClickIdPlaceholder(),
                clickIdForLanding);
    }

    private String recordClick(String channelUser,
                               String tiktokClickId,
                               String clientIpAddress,
                               String userAgent) {
        Instant now = Instant.now();
        TiktokAdClick tiktokAdClick = new TiktokAdClick();
        tiktokAdClick.setClickId(UUID.randomUUID().toString().replace("-", ""));
        tiktokAdClick.setChannelUser(channelUser.trim());
        tiktokAdClick.setTiktokClickId(tiktokClickId.trim());
        tiktokAdClick.setClientIpAddress(clientIpAddress);
        tiktokAdClick.setUserAgent(truncate(userAgent, MAXIMUM_USER_AGENT_LENGTH));
        tiktokAdClick.setClickedAt(now);
        tiktokAdClick.setCreatedAt(now);
        try {
            tiktokAdClickMapper.insert(tiktokAdClick);
            return tiktokAdClick.getClickId();
        } catch (Exception exception) {
            LOGGER.error("tiktok click insert failed channelUser={}", channelUser, exception);
            return "";
        }
    }

    private String truncate(String value, int maximumLength) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmedValue = value.trim();
        if (trimmedValue.length() <= maximumLength) {
            return trimmedValue;
        }
        return trimmedValue.substring(0, maximumLength);
    }
}
