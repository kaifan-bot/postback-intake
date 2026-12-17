package biz.bidderdesk.postback.mapper;

import biz.bidderdesk.postback.domain.ApiClient;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;

@Mapper
public interface ApiClientMapper {

    ApiClient findActiveByAccessKey(@Param("accessKey") String accessKey);

    int updateLastUsedAt(@Param("id") Long id, @Param("lastUsedAt") Instant lastUsedAt);
}
