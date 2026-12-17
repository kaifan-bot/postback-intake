package biz.bidderdesk.postback.job;

import biz.bidderdesk.postback.config.ObjectStorageProperties;
import biz.bidderdesk.postback.support.AliyunObjectStorageClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Scans rolled raw postback log files and uploads completed (non-active) files to object storage.
 * The currently written active file name ends with ".log" without a rolled index suffix pattern
 * handled conservatively: only upload *.log.gz and *.log files that are not the newest active file.
 */
@Component
public class RolledRawLogObjectStorageUploadJob {

    private static final Logger LOGGER = LoggerFactory.getLogger(RolledRawLogObjectStorageUploadJob.class);
    private static final DateTimeFormatter DAY_FOLDER = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private final ObjectStorageProperties objectStorageProperties;
    private final AliyunObjectStorageClient aliyunObjectStorageClient;

    public RolledRawLogObjectStorageUploadJob(ObjectStorageProperties objectStorageProperties,
                                              AliyunObjectStorageClient aliyunObjectStorageClient) {
        this.objectStorageProperties = objectStorageProperties;
        this.aliyunObjectStorageClient = aliyunObjectStorageClient;
    }

    @Scheduled(fixedDelayString = "${postback.object-storage.upload-scan-interval-milliseconds:60000}")
    public void uploadRolledFiles() {
        if (!aliyunObjectStorageClient.isReady()) {
            return;
        }

        Path localRawLogDirectory = Paths.get(objectStorageProperties.getLocalRawLogDirectory());
        if (!Files.isDirectory(localRawLogDirectory)) {
            return;
        }

        File[] candidateFiles = localRawLogDirectory.toFile().listFiles();
        if (candidateFiles == null || candidateFiles.length == 0) {
            return;
        }

        File activeLogFile = findNewestActiveLogFile(candidateFiles);
        Path uploadedDirectory = Paths.get(objectStorageProperties.getLocalUploadedDirectory());
        try {
            Files.createDirectories(uploadedDirectory);
        } catch (IOException exception) {
            LOGGER.error("failed to create uploaded directory {}", uploadedDirectory, exception);
            return;
        }

        for (File candidateFile : candidateFiles) {
            if (!candidateFile.isFile()) {
                continue;
            }
            if (activeLogFile != null && candidateFile.getName().equals(activeLogFile.getName())) {
                continue;
            }
            if (!isRolledLogFile(candidateFile.getName())) {
                continue;
            }
            uploadAndArchive(candidateFile, uploadedDirectory);
        }
    }

    private void uploadAndArchive(File localFile, Path uploadedDirectory) {
        String dayFolder = DAY_FOLDER.format(LocalDate.now());
        String objectKey = objectStorageProperties.getObjectKeyPrefix()
                + "/" + dayFolder + "/" + localFile.getName();
        try {
            aliyunObjectStorageClient.uploadFile(objectKey, localFile);
            Path targetPath = uploadedDirectory.resolve(localFile.getName());
            Files.move(localFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception exception) {
            LOGGER.error("failed to upload rolled raw log file={}", localFile.getAbsolutePath(), exception);
        }
    }

    private File findNewestActiveLogFile(File[] candidateFiles) {
        File newest = null;
        for (File candidateFile : candidateFiles) {
            if (!candidateFile.isFile()) {
                continue;
            }
            String fileName = candidateFile.getName();
            if (!fileName.endsWith(".log")) {
                continue;
            }
            if (fileName.endsWith(".log.gz")) {
                continue;
            }
            if (newest == null || candidateFile.lastModified() > newest.lastModified()) {
                newest = candidateFile;
            }
        }
        return newest;
    }

    private boolean isRolledLogFile(String fileName) {
        return fileName.endsWith(".log.gz")
                || (fileName.endsWith(".log") && fileName.matches(".*-\\d+\\.log"));
    }
}
