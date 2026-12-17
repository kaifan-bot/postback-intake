package biz.bidderdesk.postback.support;

import biz.bidderdesk.postback.config.ObjectStorageProperties;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PreDestroy;
import java.io.File;

@Component
public class AliyunObjectStorageClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(AliyunObjectStorageClient.class);

    private final ObjectStorageProperties objectStorageProperties;
    private volatile OSS ossClient;

    public AliyunObjectStorageClient(ObjectStorageProperties objectStorageProperties) {
        this.objectStorageProperties = objectStorageProperties;
    }

    public boolean isReady() {
        return objectStorageProperties.isEnabled()
                && StringUtils.hasText(objectStorageProperties.getEndpoint())
                && StringUtils.hasText(objectStorageProperties.getAccessKeyId())
                && StringUtils.hasText(objectStorageProperties.getAccessKeySecret())
                && StringUtils.hasText(objectStorageProperties.getBucketName());
    }

    public void uploadFile(String objectKey, File localFile) {
        OSS client = getOrCreateClient();
        client.putObject(objectStorageProperties.getBucketName(), objectKey, localFile);
        LOGGER.info("uploaded raw postback log to object storage objectKey={} localFile={}",
                objectKey, localFile.getAbsolutePath());
    }

    private OSS getOrCreateClient() {
        if (ossClient == null) {
            synchronized (this) {
                if (ossClient == null) {
                    ossClient = new OSSClientBuilder().build(
                            objectStorageProperties.getEndpoint(),
                            objectStorageProperties.getAccessKeyId(),
                            objectStorageProperties.getAccessKeySecret());
                }
            }
        }
        return ossClient;
    }

    @PreDestroy
    public void shutdown() {
        if (ossClient != null) {
            ossClient.shutdown();
        }
    }
}
