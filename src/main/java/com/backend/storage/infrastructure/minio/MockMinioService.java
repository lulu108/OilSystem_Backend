package com.backend.storage.infrastructure.minio;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@ConditionalOnProperty(prefix = "oilfield", name = "minio-enabled", havingValue = "false", matchIfMissing = true)
public class MockMinioService implements MinioService {

    private static final String DEMO_PREFIX = "/demo-storage/";

    @Override
    public String uploadImage(MultipartFile file) {
        String originalName = file == null ? "file" : file.getOriginalFilename();
        return DEMO_PREFIX + UUID.randomUUID() + "-" + safeName(originalName);
    }

    @Override
    public String uploadImage(String filename, byte[] data, String contentType) {
        return DEMO_PREFIX + safeName(filename);
    }

    @Override
    public String getFileUrl(String fileName) {
        return DEMO_PREFIX + safeName(fileName);
    }

    @Override
    public String getPresignedUrl(String objectName) {
        return DEMO_PREFIX + safeName(objectName);
    }

    @Override
    public String getPresignedPutUrl(String objectName, int expirySeconds) {
        return DEMO_PREFIX + safeName(objectName);
    }

    private String safeName(String name) {
        if (name == null || name.isBlank()) {
            return "file";
        }
        return name.replace("\\", "_").replace("/", "_");
    }
}
