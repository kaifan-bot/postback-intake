package biz.bidderdesk.postback.mapper;

import biz.bidderdesk.postback.domain.TiktokAdClick;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TiktokAdClickMapper {

    TiktokAdClick findByClickId(@Param("clickId") String clickId);

    int insert(TiktokAdClick tiktokAdClick);
}
