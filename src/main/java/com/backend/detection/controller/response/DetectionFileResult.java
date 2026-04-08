package com.backend.detection.controller.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "检测文件结果")
public class DetectionFileResult {

    @Schema(description = "原始文件名")
    private String fileName;

    @Schema(description = "结果RGB地址")
    private String resultRgbUrl;

    @Schema(description = "结果IR地址")
    private String resultIrUrl;

    @Schema(description = "融合结果地址")
    private String resultFusionUrl;

    @Schema(description = "JSON结果地址")
    private String jsonResultUrl;

    @Schema(description = "检测数量")
    private Integer detectCount;
}
