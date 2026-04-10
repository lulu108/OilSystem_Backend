package com.backend.storage.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * MinIO预签名上传响应项
 *
 * @author tyuou2
 */
@Data
@Schema(name = "MinIO预签名上传响应项")
public class UploadPresignItemResponse {

    @Schema(description = "前端自定义ID，用于关联返回项")
    private String clientId;

    @Schema(description = "媒体类型：RGB / IR / RGB_IR")
    private String mediaType;

    @Schema(description = "RGB对象Key")
    private String rgbObjectKey;

    @Schema(description = "RGB PUT预签名URL")
    private String rgbPutUrl;

    @Schema(description = "RGB GET预签名URL")
    private String rgbGetUrl;

    @Schema(description = "IR对象Key")
    private String irObjectKey;

    @Schema(description = "IR PUT预签名URL")
    private String irPutUrl;

    @Schema(description = "IR GET预签名URL")
    private String irGetUrl;
}
