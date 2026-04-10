package com.backend.storage.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * MinIO预签名上传项
 *
 * @author tyuou2
 */
@Data
@Schema(name = "MinIO预签名上传项")
public class UploadPresignItemRequest {

    @Schema(description = "前端自定义ID，用于关联返回项")
    private String clientId;

    @Schema(description = "数据类型：RGB / IR / RGB_IR")
    private String modeType;

    @Schema(description = "RGB文件原始名")
    private String rgbFileName;

    @Schema(description = "IR文件原始名")
    private String irFileName;
}
