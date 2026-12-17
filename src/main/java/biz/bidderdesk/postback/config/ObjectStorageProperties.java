package biz.bidderdesk.postback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "postback.object-storage")
public class ObjectStorageProperties {

    private boolean enabled = false;
    private String endpoint;
    private String accessKeyId;
    private String accessKeySecret;
    private String bucketName;
    private String objectKeyPrefix = "postback-raw";
    private String localRawLogDirectory = "logs/postback-raw";
    private String localUploadedDirectory = "logs/postback-raw-uploaded";
    private long uploadScanIntervalMilliseconds = 60000L;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public String getAccessKeySecret() {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret) {
        this.accessKeySecret = accessKeySecret;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getObjectKeyPrefix() {
        return objectKeyPrefix;
    }

    public void setObjectKeyPrefix(String objectKeyPrefix) {
        this.objectKeyPrefix = objectKeyPrefix;
    }

    public String getLocalRawLogDirectory() {
        return localRawLogDirectory;
    }

    public void setLocalRawLogDirectory(String localRawLogDirectory) {
        this.localRawLogDirectory = localRawLogDirectory;
    }

    public String getLocalUploadedDirectory() {
        return localUploadedDirectory;
    }

    public void setLocalUploadedDirectory(String localUploadedDirectory) {
        this.localUploadedDirectory = localUploadedDirectory;
    }

    public long getUploadScanIntervalMilliseconds() {
        return uploadScanIntervalMilliseconds;
    }

    public void setUploadScanIntervalMilliseconds(long uploadScanIntervalMilliseconds) {
        this.uploadScanIntervalMilliseconds = uploadScanIntervalMilliseconds;
    }
}
