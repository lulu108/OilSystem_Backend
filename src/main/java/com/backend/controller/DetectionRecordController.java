package com.backend.controller;

import com.backend.commom.Result;
import com.backend.entity.DetectFileRecord;
import com.backend.entity.DetectTask;
import com.backend.service.DetectionRecordService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Title: DetectionRecordController
 * @Author tyuou2
 * @Package com.backend.controller
 * @Date 2026/4/5 15:45
 * @description: 交通工具的检测记录
 */
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/api/detection/record")
@Tag(name = "检测记录", description = "检测记录查询接口")
public class DetectionRecordController {

    private final DetectionRecordService detectionRecordService;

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
        try {
            IPage<DetectTask> records = detectionRecordService.getTasksByAccountId(accountId, pageNum, pageSize);
            return Result.success(records);
        } catch (RuntimeException ex) {
            return Result.fail(500, "查询任务失败，请稍后重试");
        }
    }
    @GetMapping("/allTasks")
    public Result<IPage<DetectTask>> getAllTaskRecordsByAll(@RequestParam Integer pageNum,
                                                       @RequestParam Integer pageSize) {
        try {
            IPage<DetectTask> records = detectionRecordService.getAllTasks(pageNum, pageSize);
            return Result.success(records);
        }catch (RuntimeException ex) {
            return Result.fail(500, "查询任务失败，请稍后重试");
        }
    }

    @GetMapping("/files")
    public Result<List<DetectFileRecord>> getTaskFileRecords(@RequestParam Integer taskId) {
        if (taskId == null) {
            return Result.fail(400, "taskId不能为空");
        }
        try {
            List<DetectFileRecord> records = detectionRecordService.getRecordsByTaskId(taskId);
            return Result.success(records);
        } catch (RuntimeException ex) {
            return Result.fail(500, "查询文件记录失败，请稍后重试");
        }
    }

    @GetMapping("/tasks/summary")
    public Result<String> getTaskSummary(@RequestParam Integer taskId) {
        if (taskId == null) {
            return Result.fail(400, "taskId不能为空");
        }
        try {
            String summaryFileUrl = detectionRecordService.getSummaryFileByTaskId(taskId);
            return Result.success(summaryFileUrl);
        } catch (RuntimeException ex) {
            System.out.println("Error generating summary: " + ex.getMessage());
            return Result.fail(500, "生成任务总结失败，请稍后重试");
        }
    }
}
