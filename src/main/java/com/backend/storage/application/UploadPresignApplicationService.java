package com.backend.storage.application;

import com.backend.storage.application.dto.UploadPresignItemRequest;
import com.backend.storage.application.dto.UploadPresignItemResponse;
import com.backend.storage.application.dto.UploadPresignRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UploadPresignApplicationService {

    private static final int DEFAULT_EXPIRY_SECONDS = 900;
    private static final String PATH_SEPARATOR = "/";

    private final ObjectStorageApplicationService objectStorageApplicationService;

    public UploadPresignApplicationService(ObjectStorageApplicationService objectStorageApplicationService) {
        this.objectStorageApplicationService = objectStorageApplicationService;
    }

    public List<UploadPresignItemResponse> createPresignedPutUrls(UploadPresignRequest request) {
        int expirySeconds = request.getExpirySeconds() == null ? DEFAULT_EXPIRY_SECONDS : request.getExpirySeconds();
        String prefix = normalizePrefix(request.getPathPrefix());
        List<UploadPresignItemResponse> results = new ArrayList<>(request.getItems().size());

        for (UploadPresignItemRequest item : request.getItems()) {
            MediaSelection selection = resolveMediaSelection(item.getModeType());
            String rgbFileName = normalizeFileName(item.getRgbFileName());
            String irFileName = normalizeFileName(item.getIrFileName());

            UploadPresignItemResponse response = new UploadPresignItemResponse();
            response.setClientId(item.getClientId());
            response.setMediaType(item.getModeType());

            if (selection == MediaSelection.RGB || selection == MediaSelection.FUSION) {
                String rgbObjectKey = buildObjectKey(prefix, "rgb", rgbFileName);
                response.setRgbObjectKey(rgbObjectKey);
                response.setRgbPutUrl(objectStorageApplicationService.getPresignedPutUrl(rgbObjectKey, expirySeconds));
                response.setRgbGetUrl(objectStorageApplicationService.getFileUrl(rgbObjectKey));
            }

            if (selection == MediaSelection.IR || selection == MediaSelection.FUSION) {
                String irObjectKey = buildObjectKey(prefix, "ir", irFileName);
                response.setIrObjectKey(irObjectKey);
                response.setIrPutUrl(objectStorageApplicationService.getPresignedPutUrl(irObjectKey, expirySeconds));
                response.setIrGetUrl(objectStorageApplicationService.getFileUrl(irObjectKey));
            }

            results.add(response);
        }

        return results;
    }

    public String validate(UploadPresignRequest request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            return "文件列表不能为空";
        }
        for (UploadPresignItemRequest item : request.getItems()) {
            if (item == null || !StringUtils.hasText(item.getModeType())) {
                return "modeType不能为空";
            }
            MediaSelection selection = resolveMediaSelection(item.getModeType());
            if (selection == MediaSelection.UNKNOWN) {
                return "modeType仅支持RGB/IR/FUSION";
            }
            String rgbFileName = normalizeFileName(item.getRgbFileName());
            String irFileName = normalizeFileName(item.getIrFileName());
            if (selection == MediaSelection.RGB && !StringUtils.hasText(rgbFileName)) {
                return "RGB文件名不能为空";
            }
            if (selection == MediaSelection.IR && !StringUtils.hasText(irFileName)) {
                return "IR文件名不能为空";
            }
            if (selection == MediaSelection.FUSION && (!StringUtils.hasText(rgbFileName) || !StringUtils.hasText(irFileName))) {
                return "FUSION必须同时提供两个文件名";
            }
        }
        return null;
    }

    private MediaSelection resolveMediaSelection(String mediaType) {
        String normalized = mediaType.trim().toUpperCase();
        return switch (normalized) {
            case "RGB" -> MediaSelection.RGB;
            case "IR" -> MediaSelection.IR;
            case "FUSION", "RGB+IR", "RGB_IR", "BOTH" -> MediaSelection.FUSION;
            default -> MediaSelection.UNKNOWN;
        };
    }

    private String buildObjectKey(String prefix, String type, String fileName) {
        String safeName = StringUtils.hasText(fileName) ? fileName : "file";
        String unique = UUID.randomUUID().toString().replace("-", "");
        if (StringUtils.hasText(prefix)) {
            return prefix + PATH_SEPARATOR + type + PATH_SEPARATOR + unique + "_" + safeName;
        }
        return type + PATH_SEPARATOR + unique + "_" + safeName;
    }

    private String normalizeFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return null;
        }
        String normalized = fileName.trim().replace("\\", PATH_SEPARATOR);
        int lastSlash = normalized.lastIndexOf(PATH_SEPARATOR);
        if (lastSlash >= 0) {
            normalized = normalized.substring(lastSlash + 1);
        }
        return normalized;
    }

    private String normalizePrefix(String prefix) {
        if (!StringUtils.hasText(prefix)) {
            return null;
        }
        String normalized = prefix.trim().replace("\\", PATH_SEPARATOR);
        while (normalized.startsWith(PATH_SEPARATOR)) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith(PATH_SEPARATOR)) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return StringUtils.hasText(normalized) ? normalized : null;
    }

    private enum MediaSelection {
        RGB,
        IR,
        FUSION,
        UNKNOWN
    }
}
