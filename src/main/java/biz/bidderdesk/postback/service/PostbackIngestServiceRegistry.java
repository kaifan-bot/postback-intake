package biz.bidderdesk.postback.service;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PostbackIngestServiceRegistry {

    private final Map<String, PostbackIngestService> servicesByPlatform =
            new HashMap<String, PostbackIngestService>();

    public PostbackIngestServiceRegistry(List<PostbackIngestService> postbackIngestServices) {
        if (postbackIngestServices == null) {
            return;
        }
        for (PostbackIngestService postbackIngestService : postbackIngestServices) {
            String platform = normalizePlatform(postbackIngestService.platform());
            if (platform == null) {
                throw new IllegalStateException("入库服务缺少 platform");
            }
            if (servicesByPlatform.containsKey(platform)) {
                throw new IllegalStateException("重复的入库平台: " + platform);
            }
            servicesByPlatform.put(platform, postbackIngestService);
        }
    }

    public PostbackIngestService findByPlatform(String platform) {
        String normalizedPlatform = normalizePlatform(platform);
        if (normalizedPlatform == null) {
            return null;
        }
        return servicesByPlatform.get(normalizedPlatform);
    }

    private String normalizePlatform(String platform) {
        if (!StringUtils.hasText(platform)) {
            return null;
        }
        return platform.trim().toLowerCase();
    }
}
