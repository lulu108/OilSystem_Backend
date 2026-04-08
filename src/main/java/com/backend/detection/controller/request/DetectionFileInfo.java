package com.backend.detection.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "检测文件信息")
public class DetectionFileInfo {

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "媒体类型")
    private String mediaType;

    @Schema(description = "RGB地址")
    private String rgbUrl;

    @Schema(description = "IR地址")
    private String irUrl;
}
