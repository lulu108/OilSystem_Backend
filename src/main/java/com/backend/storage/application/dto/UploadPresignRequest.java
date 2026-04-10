package com.backend.storage.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * MinIO预签名上传请求
 *
 * @author tyuou2
 */
@Data
@Schema(name = "MinIO预签名上传请求")
public class UploadPresignRequest {

    @Schema(description = "上传项列表")
    private List<UploadPresignItemRequest> items;

    @Schema(description = "预签名过期时间(秒)，不填使用默认值")
    private Integer expirySeconds;

    @Schema(description = "对象前缀，例如: detection/input")
    private String pathPrefix;
}
