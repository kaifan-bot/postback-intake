package biz.bidderdesk.postback.mapper;

import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.domain.ApiClientStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.Instant;
import java.util.List;

@Mapper
public interface ApiClientMapper {

    ApiClient findActiveByAccessKey(@Param("accessKey") String accessKey);

    ApiClient findById(@Param("id") Long id);

    List<ApiClient> findAll();

    int insert(ApiClient apiClient);

    int updateStatus(@Param("id") Long id, @Param("status") ApiClientStatus status);

    int updateLastUsedAt(@Param("id") Long id, @Param("lastUsedAt") Instant lastUsedAt);
}
