package com.backend.storage.application;

import com.backend.storage.infrastructure.minio.MinioService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ObjectStorageApplicationService {

    private final MinioService minioService;

    public ObjectStorageApplicationService(MinioService minioService) {
        this.minioService = minioService;
    }

    public String uploadImage(MultipartFile file) {
        return minioService.uploadImage(file);
    }

    public String upload(String fileName, byte[] data, String contentType) {
        return minioService.uploadImage(fileName, data, contentType);
    }

    public String getFileUrl(String objectKey) {
        return minioService.getFileUrl(objectKey);
    }

    public String getPresignedPutUrl(String objectKey, int expirySeconds) {
        return minioService.getPresignedPutUrl(objectKey, expirySeconds);
    }
}
