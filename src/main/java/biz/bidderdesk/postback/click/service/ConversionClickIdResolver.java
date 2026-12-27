package biz.bidderdesk.postback.click.service;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import biz.bidderdesk.postback.domain.ConversionRecord;

/**
 * 从某个平台的转化记录里取出我们自己的 click_id。
 */
public interface ConversionClickIdResolver {

    String platform();

    String resolveClickId(ConversionRecord conversionRecord, ChannelPromotionLinkRecord promotionLinkRecord);
}
