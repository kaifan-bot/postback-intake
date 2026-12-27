package biz.bidderdesk.postback.mapper;

import biz.bidderdesk.postback.domain.ChannelPromotionLinkRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChannelPromotionLinkRecordMapper {

    ChannelPromotionLinkRecord findByChannelUser(@Param("channelUser") String channelUser);

    java.util.List<ChannelPromotionLinkRecord> findAll();

    java.util.List<ChannelPromotionLinkRecord> findMissingOfferId();

    int insert(ChannelPromotionLinkRecord promotionLinkRecord);

    int updateByChannelUser(ChannelPromotionLinkRecord promotionLinkRecord);
}
