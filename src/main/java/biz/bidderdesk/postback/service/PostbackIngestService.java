package biz.bidderdesk.postback.service;

import biz.bidderdesk.postback.domain.ApiClient;

import java.util.Map;

/**
 * 各联盟平台自己的入库实现。控制器只按路径找到对应实现，不解析平台字段。
 */
public interface PostbackIngestService {

    /**
     * 路径 {@code /postback/{platform}} 里的平台名，例如 {@code involve}。
     */
    String platform();

    /**
     * 这个平台允许使用的 {@code api_client.channel}。
     */
    String channel();

    PostbackIngestResult ingest(ApiClient apiClient,
                                String requestId,
                                Map<String, String> queryParameters) throws PostbackParseException;
}
