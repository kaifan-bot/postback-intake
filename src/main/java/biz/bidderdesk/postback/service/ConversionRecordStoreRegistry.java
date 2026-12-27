package biz.bidderdesk.postback.service;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ConversionRecordStoreRegistry {

    private final List<ConversionRecordStore> stores;
    private final Map<String, ConversionRecordStore> storesByPlatform =
            new HashMap<String, ConversionRecordStore>();

    public ConversionRecordStoreRegistry(List<ConversionRecordStore> conversionRecordStores) {
        this.stores = conversionRecordStores == null
                ? Collections.<ConversionRecordStore>emptyList()
                : new ArrayList<ConversionRecordStore>(conversionRecordStores);
        for (ConversionRecordStore conversionRecordStore : this.stores) {
            String platform = normalizePlatform(conversionRecordStore.platform());
            if (platform == null) {
                throw new IllegalStateException("转化仓储缺少 platform");
            }
            if (storesByPlatform.containsKey(platform)) {
                throw new IllegalStateException("重复的转化平台: " + platform);
            }
            storesByPlatform.put(platform, conversionRecordStore);
        }
    }

    public List<ConversionRecordStore> listStores() {
        return stores;
    }

    public ConversionRecordStore findByPlatform(String platform) {
        String normalizedPlatform = normalizePlatform(platform);
        if (normalizedPlatform == null) {
            return null;
        }
        return storesByPlatform.get(normalizedPlatform);
    }

    private String normalizePlatform(String platform) {
        if (!StringUtils.hasText(platform)) {
            return null;
        }
        return platform.trim().toLowerCase();
    }
}
