package com.backend.detection.controller.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "检测结果响应")
public class DetectionResultResponse {

    @Schema(description = "任务状态")
    private String status;

    @Schema(description = "进度百分比")
    private Integer progress;

    @Schema(description = "总数")
    private Integer totalCount;

    @Schema(description = "已完成数")
    private Integer finishedCount;

    @Schema(description = "单文件结果")
    private DetectionFileResult fileResult;
}
