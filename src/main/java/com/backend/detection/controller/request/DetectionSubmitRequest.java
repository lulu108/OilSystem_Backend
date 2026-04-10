package com.backend.detection.controller.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(name = "检测任务提交请求")
public class DetectionSubmitRequest {

    @Schema(description = "用户ID")
    private Integer accountId;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "检测模式")
    private String modeType;

    @Schema(description = "通知邮箱")
    private String notifyEmail;

    @Schema(description = "文件列表")
    private List<DetectionFileInfo> files;
}
