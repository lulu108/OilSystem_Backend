package com.backend.detection.controller;

import com.backend.common.response.Result;
import com.backend.detection.application.DetectionQueryApplicationService;
import com.backend.detection.domain.model.DetectFileRecord;
import com.backend.detection.domain.model.DetectTask;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/api/detection/record")
@Tag(name = "检测记录", description = "检测记录查询接口")
public class DetectionRecordController {

    private final DetectionQueryApplicationService detectionQueryApplicationService;

    @GetMapping("/all")
    public Result<IPage<DetectTask>> getAllTaskRecords(@RequestParam Integer accountId,
                                                       @RequestParam Integer pageNum,
                                                       @RequestParam Integer pageSize) {
        if (accountId == null) {
            return Result.fail(400, "accountId不能为空");
        }
        if (pageNum == null || pageNum < 1) {
            return Result.fail(400, "pageNum必须大于等于1");
        }
        if (pageSize == null || pageSize < 1) {
            return Result.fail(400, "pageSize必须大于等于1");
        }
        return Result.success(detectionQueryApplicationService.getTasksByAccountId(accountId, pageNum, pageSize));
    }

    @GetMapping("/allTasks")
    public Result<IPage<DetectTask>> getAllTaskRecordsByAll(@RequestParam Integer pageNum,
                                                            @RequestParam Integer pageSize) {
        return Result.success(detectionQueryApplicationService.getAllTasks(pageNum, pageSize));
    }

    @GetMapping("/files")
    public Result<List<DetectFileRecord>> getTaskFileRecords(@RequestParam Integer taskId) {
        if (taskId == null) {
            return Result.fail(400, "taskId不能为空");
        }
        return Result.success(detectionQueryApplicationService.getRecordsByTaskId(taskId));
    }

    @GetMapping("/tasks/summary")
    public Result<String> getTaskSummary(@RequestParam Integer taskId) {
        if (taskId == null) {
            return Result.fail(400, "taskId不能为空");
        }
        try {
            return Result.success(detectionQueryApplicationService.getSummaryFileByTaskId(taskId));
        } catch (RuntimeException ex) {
            return Result.fail(500, "生成任务总结失败，请稍后重试");
        }
    }
}
