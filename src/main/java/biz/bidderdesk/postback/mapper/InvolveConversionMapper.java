package biz.bidderdesk.postback.mapper;

import biz.bidderdesk.postback.domain.InvolveConversion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InvolveConversionMapper {

    InvolveConversion findByConversionId(@Param("conversionId") String conversionId);

    int insert(InvolveConversion involveConversion);

    int updateByConversionId(InvolveConversion involveConversion);
}
