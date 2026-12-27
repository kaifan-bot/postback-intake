package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.config.AdminApiProperties;
import biz.bidderdesk.postback.domain.ApiClient;
import biz.bidderdesk.postback.domain.ApiClientStatus;
import biz.bidderdesk.postback.mapper.ApiClientMapper;
import biz.bidderdesk.postback.web.dto.ApiClientView;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ApiClientAdminService {

    public static final String CHANNEL_INVOLVE_POSTBACK = "involve_postback";

    private static final String INVOLVE_POSTBACK_QUERY =
            "conversion_id={conversion_id}&status={status}&datetime_conversion={datetime_conversion}"
                    + "&payout_local={payout_local}&order_id={order_id}&offer_id={offer_id}&offer_name={offer_name}"
                    + "&datetime_conversion_updated={datetime_conversion_updated}&sale_amount_local={sale_amount_local}"
                    + "&conversion_currency={conversion_currency}"
                    + "&aff_sub={aff_sub}&aff_sub2={aff_sub2}&aff_sub3={aff_sub3}&aff_sub4={aff_sub4}"
                    + "&adv_sub={adv_sub}&adv_sub2={adv_sub2}&adv_sub3={adv_sub3}&adv_sub4={adv_sub4}&adv_sub5={adv_sub5}";

    private final ApiClientMapper apiClientMapper;
    private final AdminApiProperties adminApiProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public ApiClientAdminService(ApiClientMapper apiClientMapper, AdminApiProperties adminApiProperties) {
        this.apiClientMapper = apiClientMapper;
        this.adminApiProperties = adminApiProperties;
    }

    public List<ApiClientView> listClients() {
        List<ApiClient> apiClients = apiClientMapper.findAll();
        List<ApiClientView> views = new ArrayList<ApiClientView>();
        if (apiClients == null) {
            return views;
        }
        for (ApiClient apiClient : apiClients) {
            views.add(toView(apiClient, false));
        }
        return views;
    }

    public ApiClientView findClient(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("找不到这个 access_key");
        }
        ApiClient apiClient = apiClientMapper.findById(id);
        if (apiClient == null) {
            throw new IllegalArgumentException("找不到这个 access_key");
        }
        ApiClientView view = toView(apiClient, true);
        view.setHint("这是完整 access_key 和 Involve PB 地址。Involve 通知类型请同时勾选 created 和 updated。");
        return view;
    }

    public ApiClientView createClient(String channel) {
        if (!CHANNEL_INVOLVE_POSTBACK.equals(channel)) {
            throw new IllegalArgumentException("渠道只能选择 Involve");
        }
        ApiClient apiClient = new ApiClient();
        apiClient.setAccessKey(generateAccessKey());
        apiClient.setChannel(CHANNEL_INVOLVE_POSTBACK);
        apiClient.setStatus(ApiClientStatus.active);
        apiClient.setCreatedAt(Instant.now());
        apiClientMapper.insert(apiClient);
        ApiClientView view = toView(apiClient, true);
        view.setHint("请复制完整 access_key 和 PB 地址。之后也可以在列表里点查看。Involve 通知类型请同时勾选 created 和 updated。");
        return view;
    }

    public ApiClientView updateStatus(Long id, String status) {
        ApiClientStatus apiClientStatus = parseStatus(status);
        ApiClient existing = apiClientMapper.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("找不到这个 access_key");
        }
        apiClientMapper.updateStatus(id, apiClientStatus);
        existing.setStatus(apiClientStatus);
        ApiClientView view = toView(existing, false);
        if (apiClientStatus == ApiClientStatus.disabled) {
            view.setHint("已停用。这个 key 的新 PB 进不来，已经入库的记录还在。");
        } else {
            view.setHint("已启用。Involve 可以继续用这个 key 回传。");
        }
        return view;
    }

    private ApiClientView toView(ApiClient apiClient, boolean includeFullAccessKey) {
        ApiClientView view = new ApiClientView();
        view.setId(apiClient.getId());
        view.setAccessKeyMasked(maskAccessKey(apiClient.getAccessKey()));
        if (includeFullAccessKey) {
            view.setAccessKey(apiClient.getAccessKey());
            view.setPostbackUrl(buildPostbackUrl(apiClient.getAccessKey()));
        }
        view.setChannel(apiClient.getChannel());
        view.setStatus(apiClient.getStatus() == null ? null : apiClient.getStatus().name());
        view.setCreatedAt(apiClient.getCreatedAt());
        view.setLastUsedAt(apiClient.getLastUsedAt());
        return view;
    }

    private String buildPostbackUrl(String accessKey) {
        return trimTrailingSlash(adminApiProperties.getPublicBaseUrl())
                + "/postback/" + InvolvePostbackIngestService.PLATFORM
                + "?access_key=" + accessKey + "&" + INVOLVE_POSTBACK_QUERY;
    }

    private String generateAccessKey() {
        byte[] randomBytes = new byte[16];
        secureRandom.nextBytes(randomBytes);
        StringBuilder builder = new StringBuilder();
        for (byte randomByte : randomBytes) {
            builder.append(String.format("%02x", randomByte));
        }
        return builder.toString();
    }

    private String maskAccessKey(String accessKey) {
        if (!StringUtils.hasText(accessKey) || accessKey.length() <= 4) {
            return "****";
        }
        return "****" + accessKey.substring(accessKey.length() - 4);
    }

    private ApiClientStatus parseStatus(String status) {
        if ("active".equals(status)) {
            return ApiClientStatus.active;
        }
        if ("disabled".equals(status)) {
            return ApiClientStatus.disabled;
        }
        throw new IllegalArgumentException("状态只能选择启用或停用");
    }

    private String trimTrailingSlash(String value) {
        if (!StringUtils.hasText(value)) {
            return "https://track.bidderdesk.com";
        }
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
