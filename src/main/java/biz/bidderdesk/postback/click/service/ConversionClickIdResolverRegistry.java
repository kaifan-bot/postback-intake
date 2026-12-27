package biz.bidderdesk.postback.click.service;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ConversionClickIdResolverRegistry {

    private final Map<String, ConversionClickIdResolver> resolversByPlatform =
            new HashMap<String, ConversionClickIdResolver>();

    public ConversionClickIdResolverRegistry(List<ConversionClickIdResolver> conversionClickIdResolvers) {
        if (conversionClickIdResolvers == null) {
            return;
        }
        for (ConversionClickIdResolver conversionClickIdResolver : conversionClickIdResolvers) {
            String platform = normalizePlatform(conversionClickIdResolver.platform());
            if (platform == null) {
                throw new IllegalStateException("点击 ID 解析器缺少 platform");
            }
            if (resolversByPlatform.containsKey(platform)) {
                throw new IllegalStateException("重复的点击 ID 解析平台: " + platform);
            }
            resolversByPlatform.put(platform, conversionClickIdResolver);
        }
    }

    public ConversionClickIdResolver findByPlatform(String platform) {
        String normalizedPlatform = normalizePlatform(platform);
        if (normalizedPlatform == null) {
            return null;
        }
        return resolversByPlatform.get(normalizedPlatform);
    }

    private String normalizePlatform(String platform) {
        if (!StringUtils.hasText(platform)) {
            return null;
        }
        return platform.trim().toLowerCase();
    }
}
