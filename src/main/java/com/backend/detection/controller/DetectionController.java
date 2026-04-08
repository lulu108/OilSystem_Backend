package com.backend.detection.controller;

import com.backend.common.response.Result;
import com.backend.detection.application.DetectionQueryApplicationService;
import com.backend.detection.application.DetectionTaskApplicationService;
import com.backend.detection.controller.request.DetectionSubmitRequest;
import com.backend.detection.controller.response.DetectionResultResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/api/detection")
@Tag(name = "检测任务", description = "检测任务接口")
public class DetectionController {

    private final DetectionTaskApplicationService detectionTaskApplicationService;
    private final DetectionQueryApplicationService detectionQueryApplicationService;

    @PostMapping("/submit")
    public Result<String> submitTask(@RequestBody DetectionSubmitRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getFiles())) {
            return Result.fail(400, "文件列表不能为空");
        }
        if (!StringUtils.hasText(request.getModeType())) {
            return Result.fail(400, "modeType不能为空");
        }
        String validationMessage = detectionTaskApplicationService.validateSubmitRequest(request);
        if (validationMessage != null) {
            return Result.fail(400, validationMessage);
        }
        return Result.success(detectionTaskApplicationService.submitTask(request));
    }

    @GetMapping("/result/{batchId}")
    public Result<DetectionResultResponse> getResult(@PathVariable String batchId) {
        DetectionResultResponse response = detectionQueryApplicationService.getResult(batchId);
        return response == null ? Result.fail(404, "任务不存在") : Result.success(response);
    }
}
