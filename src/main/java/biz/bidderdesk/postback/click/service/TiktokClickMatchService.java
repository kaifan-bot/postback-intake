package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ConversionRecord;
import biz.bidderdesk.postback.domain.TiktokAdClick;
import biz.bidderdesk.postback.mapper.ChannelPromotionLinkRecordMapper;
import biz.bidderdesk.postback.mapper.TiktokAdClickMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TiktokClickMatchService {

    private final ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper;
    private final TiktokAdClickMapper tiktokAdClickMapper;
    private final ConversionClickIdResolverRegistry conversionClickIdResolverRegistry;
    private final TiktokClickMatchDecider tiktokClickMatchDecider;

    public TiktokClickMatchService(ChannelPromotionLinkRecordMapper channelPromotionLinkRecordMapper,
                                   TiktokAdClickMapper tiktokAdClickMapper,
                                   ConversionClickIdResolverRegistry conversionClickIdResolverRegistry,
                                   TiktokClickMatchDecider tiktokClickMatchDecider) {
        this.channelPromotionLinkRecordMapper = channelPromotionLinkRecordMapper;
        this.tiktokAdClickMapper = tiktokAdClickMapper;
        this.conversionClickIdResolverRegistry = conversionClickIdResolverRegistry;
        this.tiktokClickMatchDecider = tiktokClickMatchDecider;
    }

    public void matchPostbackClick(ConversionRecord conversionRecord) {
        ChannelPromotionLinkRecord promotionLinkRecord = null;
        if (StringUtils.hasText(conversionRecord.getChannelUser())) {
            promotionLinkRecord = channelPromotionLinkRecordMapper.findByChannelUser(
                    conversionRecord.getChannelUser().trim());
        }

        String clickId = resolveClickId(conversionRecord, promotionLinkRecord);
        TiktokAdClick tiktokAdClick = null;
        if (StringUtils.hasText(clickId)) {
            tiktokAdClick = tiktokAdClickMapper.findByClickId(clickId.trim());
        }

        tiktokClickMatchDecider.applyMatch(conversionRecord, promotionLinkRecord, tiktokAdClick, clickId);
    }

    private String resolveClickId(ConversionRecord conversionRecord,
                                  ChannelPromotionLinkRecord promotionLinkRecord) {
        ConversionClickIdResolver conversionClickIdResolver =
                conversionClickIdResolverRegistry.findByPlatform(conversionRecord.getPlatform());
        if (conversionClickIdResolver == null) {
            return conversionRecord.getClickId();
        }
        return conversionClickIdResolver.resolveClickId(conversionRecord, promotionLinkRecord);
    }
}
