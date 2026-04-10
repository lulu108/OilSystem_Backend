package com.backend.account.infrastructure.storage;

import com.backend.storage.infrastructure.minio.MinioService;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class AccountAvatarStorageGateway {

    private final MinioService minioService;

    public AccountAvatarStorageGateway(MinioService minioService) {
        this.minioService = minioService;
    }

    public String uploadAvatar(MultipartFile file) {
        return minioService.uploadImage(file);
    }
}
