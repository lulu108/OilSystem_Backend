package com.backend.controller;

import com.backend.commom.Result;
import com.backend.entity.vo.request.UploadPresignItemRequest;
import com.backend.entity.vo.request.UploadPresignRequest;
import com.backend.entity.vo.response.UploadPresignItemResponse;
import com.backend.service.MinioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * MinIO预签名上传接口
 *
 * @author tyuou2
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/minio")
@Tag(name = "MinIO上传", description = "MinIO预签名上传接口")
public class MinioUploadController {

    private static final int DEFAULT_EXPIRY_SECONDS = 900;
    private static final String MEDIA_RGB = "RGB";
    private static final String MEDIA_IR = "IR";
    private static final String MEDIA_BOTH = "FUSION";
    private static final String MEDIA_BOTH_ALT = "RGB+IR";
    private static final String MEDIA_BOTH_ALT2 = "RGB_IR";
    private static final String MEDIA_BOTH_ALT3 = "BOTH";
    private static final String PATH_SEPARATOR = "/";

    private final MinioService minioService;

    @PostMapping("/presigned-put")
    public Result<List<UploadPresignItemResponse>> createPresignedPutUrls(@RequestBody UploadPresignRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getItems())) {
            return Result.fail(400, "文件列表不能为空");
        }

        int expirySeconds = request.getExpirySeconds() == null ? DEFAULT_EXPIRY_SECONDS : request.getExpirySeconds();
        String prefix = normalizePrefix(request.getPathPrefix());

        List<UploadPresignItemResponse> results = new ArrayList<>(request.getItems().size());
        for (UploadPresignItemRequest item : request.getItems()) {
            if (item == null || !StringUtils.hasText(item.getMediaType())) {
                return Result.fail(400, "mediaType不能为空");
            }

            MediaSelection selection = resolveMediaSelection(item.getMediaType());
            if (selection == MediaSelection.UNKNOWN) {
                return Result.fail(400, "mediaType仅支持RGB/IR/RGB_IR");
            }

            String rgbFileName = normalizeFileName(item.getRgbFileName());
            String irFileName = normalizeFileName(item.getIrFileName());

            if (selection == MediaSelection.RGB) {
                if (!StringUtils.hasText(rgbFileName)) {
                    return Result.fail(400, "RGB文件名不能为空");
                }
                if (StringUtils.hasText(irFileName)) {
                    return Result.fail(400, "mediaType为RGB时不能提供IR文件名");
                }
            }

            if (selection == MediaSelection.IR) {
                if (!StringUtils.hasText(irFileName)) {
                    return Result.fail(400, "IR文件名不能为空");
                }
                if (StringUtils.hasText(rgbFileName)) {
                    return Result.fail(400, "mediaType为IR时不能提供RGB文件名");
                }
            }

            if (selection == MediaSelection.FUSION) {
                if (!StringUtils.hasText(rgbFileName) || !StringUtils.hasText(irFileName)) {
                    return Result.fail(400, "RGB+IR必须同时提供两个文件名");
                }
            }

            UploadPresignItemResponse response = new UploadPresignItemResponse();
            response.setClientId(item.getClientId());
            response.setMediaType(item.getMediaType());

            if (selection == MediaSelection.RGB || selection == MediaSelection.FUSION) {
                String rgbObjectKey = buildObjectKey(prefix, "rgb", rgbFileName);
                response.setRgbObjectKey(rgbObjectKey);
                response.setRgbPutUrl(minioService.getPresignedPutUrl(rgbObjectKey, expirySeconds));
                response.setRgbGetUrl(minioService.getFileUrl(rgbObjectKey));
            }

            if (selection == MediaSelection.IR || selection == MediaSelection.FUSION) {
                String irObjectKey = buildObjectKey(prefix, "ir", irFileName);
                response.setIrObjectKey(irObjectKey);
                response.setIrPutUrl(minioService.getPresignedPutUrl(irObjectKey, expirySeconds));
                response.setIrGetUrl(minioService.getFileUrl(irObjectKey));
            }

            results.add(response);
        }

        return Result.success(results);
    }

    private MediaSelection resolveMediaSelection(String mediaType) {
        String normalized = mediaType.trim().toUpperCase();
        if (MEDIA_RGB.equals(normalized)) {
            return MediaSelection.RGB;
        }
        if (MEDIA_IR.equals(normalized)) {
            return MediaSelection.IR;
        }
        if (MEDIA_BOTH.equals(normalized) || MEDIA_BOTH_ALT.equals(normalized)
                || MEDIA_BOTH_ALT2.equals(normalized) || MEDIA_BOTH_ALT3.equals(normalized)) {
            return MediaSelection.FUSION;
        }
        return MediaSelection.UNKNOWN;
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
        /** RGB */
        RGB,
        /** IR */
        IR,
        /** RGB+IR */
        FUSION,
        /** 未识别 */
        UNKNOWN
    }
}
