package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.mapper.ApiClientMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Service
public class ApiClientAuthenticationService {

    private final ApiClientMapper apiClientMapper;

    public ApiClientAuthenticationService(ApiClientMapper apiClientMapper) {
        this.apiClientMapper = apiClientMapper;
    }

    public ApiClient authenticate(String accessKey) {
        if (!StringUtils.hasText(accessKey)) {
            return null;
        }
        ApiClient apiClient = apiClientMapper.findActiveByAccessKey(accessKey.trim());
        if (apiClient == null) {
            return null;
        }
        apiClientMapper.updateLastUsedAt(apiClient.getId(), Instant.now());
        return apiClient;
    }
}
