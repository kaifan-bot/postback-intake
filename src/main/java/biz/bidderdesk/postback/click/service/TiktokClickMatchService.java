package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.TiktokAdClick;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import biz.bidderdesk.postback.mapper.TiktokAdClickMapper;
import biz.bidderdesk.postback.notify.service.PromotionAffiliateFieldResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TiktokClickMatchService {

    private final ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper;
    private final TiktokAdClickMapper tiktokAdClickMapper;
    private final PromotionAffiliateFieldResolver promotionAffiliateFieldResolver;
    private final TiktokClickMatchDecider tiktokClickMatchDecider;

    public TiktokClickMatchService(ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper,
                                   TiktokAdClickMapper tiktokAdClickMapper,
                                   PromotionAffiliateFieldResolver promotionAffiliateFieldResolver,
                                   TiktokClickMatchDecider tiktokClickMatchDecider) {
        this.channelPromotionLinkRecordMapper = channelPromotionLinkRecordMapper;
        this.tiktokAdClickMapper = tiktokAdClickMapper;
        this.promotionAffiliateFieldResolver = promotionAffiliateFieldResolver;
        this.tiktokClickMatchDecider = tiktokClickMatchDecider;
    }

    public void matchPostbackClick(InvolveConversion involveConversion) {
        ChannelPromotionLinkRecord promotionLinkRecord = null;
        if (StringUtils.hasText(involveConversion.getAffiliateSub1())) {
            promotionLinkRecord = channelPromotionLinkRecordMapper.findByChannelUser(
                    involveConversion.getAffiliateSub1().trim());
        }

        TiktokAdClick tiktokAdClick = null;
        if (promotionLinkRecord != null) {
            String clickId = promotionAffiliateFieldResolver.resolveClickId(
                    involveConversion, promotionLinkRecord);
            if (StringUtils.hasText(clickId)) {
                tiktokAdClick = tiktokAdClickMapper.findByClickId(clickId.trim());
            }
        }

        tiktokClickMatchDecider.applyMatch(involveConversion, promotionLinkRecord, tiktokAdClick);
    }
}
