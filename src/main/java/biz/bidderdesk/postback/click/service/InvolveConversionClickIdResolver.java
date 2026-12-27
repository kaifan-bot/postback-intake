package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.InvolveConversion;
import biz.bidderdesk.postback.domain.TiktokAdClick;
import biz.bidderdesk.postback.mapper.TiktokAdClickMapper;
import biz.bidderdesk.postback.notify.service.PromotionAffiliateFieldResolver;
import biz.bidderdesk.postback.service.InvolvePostbackIngestService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class InvolveConversionClickIdResolver implements ConversionClickIdResolver {

    private final PromotionAffiliateFieldResolver promotionAffiliateFieldResolver;
    private final TiktokAdClickMapper tiktokAdClickMapper;

    public InvolveConversionClickIdResolver(PromotionAffiliateFieldResolver promotionAffiliateFieldResolver,
                                            TiktokAdClickMapper tiktokAdClickMapper) {
        this.promotionAffiliateFieldResolver = promotionAffiliateFieldResolver;
        this.tiktokAdClickMapper = tiktokAdClickMapper;
    }

    @Override
    public String platform() {
        return InvolvePostbackIngestService.PLATFORM;
    }

    @Override
    public String resolveClickId(ConversionRecord conversionRecord,
                                 ChannelPromotionLinkRecord promotionLinkRecord) {
        if (!(conversionRecord instanceof InvolveConversion)) {
            return conversionRecord == null ? null : conversionRecord.getClickId();
        }
        InvolveConversion involveConversion = (InvolveConversion) conversionRecord;
        if (promotionLinkRecord != null) {
            return promotionAffiliateFieldResolver.resolveClickId(involveConversion, promotionLinkRecord);
        }
        return findClickIdFromAffiliateSubs(involveConversion);
    }

    private String findClickIdFromAffiliateSubs(InvolveConversion involveConversion) {
        String[] affiliateSubs = new String[] {
                involveConversion.getAffiliateSub2(),
                involveConversion.getAffiliateSub3(),
                involveConversion.getAffiliateSub4()
        };
        for (String affiliateSub : affiliateSubs) {
            if (!StringUtils.hasText(affiliateSub)) {
                continue;
            }
            TiktokAdClick tiktokAdClick = tiktokAdClickMapper.findByClickId(affiliateSub.trim());
            if (tiktokAdClick != null) {
                return affiliateSub.trim();
            }
        }
        return null;
    }
}
