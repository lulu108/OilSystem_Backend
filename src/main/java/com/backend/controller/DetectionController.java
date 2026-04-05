package com.backend.controller;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.commom.Result;
import com.backend.config.DetectionProperties;
import com.backend.entity.DetectFileRecord;
import com.backend.entity.DetectTask;
import com.backend.entity.vo.request.DetectionFileInfo;
import com.backend.entity.vo.request.DetectionSubmitRequest;
import com.backend.entity.vo.response.DetectionFileResult;
import com.backend.entity.vo.response.DetectionResultResponse;
import com.backend.mapper.DetectFileRecordMapper;
import com.backend.mapper.DetectTaskMapper;
import com.backend.mq.DetectionTaskMessage;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Detection task controller.
 */
@RestController
@CrossOrigin
@RequiredArgsConstructor
@RequestMapping("/api/detection")
@Tag(name = "检测任务", description = "检测任务接口")
public class DetectionController {

    private final DetectTaskMapper detectTaskMapper;
    private final DetectFileRecordMapper detectFileRecordMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final AmqpTemplate amqpTemplate;
    private final DetectionProperties detectionProperties;

    @PostMapping("/submit")
    public Result<String> submitTask(@RequestBody DetectionSubmitRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getFiles())) {
            return Result.fail(400, "文件列表不能为空");
        }
        if (!StringUtils.hasText(request.getModeType())) {
            return Result.fail(400, "modeType不能为空");
        }

        List<DetectionFileInfo> files = request.getFiles();
        boolean isBatch = files.size() > 1;
        if (isBatch && !StringUtils.hasText(request.getNotifyEmail())) {
            return Result.fail(400, "批量任务必须提供通知邮箱");
        }
        Integer batchMax = detectionProperties.getBatchMax();
        if (batchMax != null && files.size() > batchMax) {
            return Result.fail(400, "批量任务超出最大数量限制");
        }

        String batchId = UUID.randomUUID().toString().replace("-", "");

        DetectTask task = new DetectTask();
        task.setAccountId(request.getAccountId());
        task.setBatchId(batchId);
        task.setTaskName(request.getTaskName());
        task.setModeType(request.getModeType());
        task.setTotalCount(files.size());
        task.setSuccessCount(0);
        task.setFailCount(0);
        task.setStatus("PROCESSING");
        task.setNotifyEmail(isBatch ? request.getNotifyEmail() : null);
        detectTaskMapper.insert(task);

        for (DetectionFileInfo file : files) {
            DetectFileRecord record = new DetectFileRecord();
            record.setTaskId(task.getId());
            record.setFileName(file.getFileName());
            record.setMediaType(file.getMediaType());

            String rgbUrl = file.getRgbUrl();
            String irUrl = file.getIrUrl();
            if( rgbUrl != null && rgbUrl.contains("?")) {
                rgbUrl = rgbUrl.substring(0, rgbUrl.indexOf("?"));
            }
            if( irUrl != null && irUrl.contains("?")) {
                irUrl = irUrl.substring(0, irUrl.indexOf("?"));
            }
            file.setRgbUrl(rgbUrl);
            file.setIrUrl(irUrl);
            record.setOriginalRgbUrl(rgbUrl);
            record.setOriginalIrUrl(irUrl);


            record.setStatus("PROCESSING");
            detectFileRecordMapper.insert(record);

            DetectionTaskMessage message = new DetectionTaskMessage();
            message.setRecordId(record.getId());
            message.setTaskId(task.getId());
            message.setBatchId(batchId);
            message.setModeType(request.getModeType());
            message.setMediaType(file.getMediaType());
            message.setRgbUrl(file.getRgbUrl());
            message.setIrUrl(file.getIrUrl());
            message.setIsBatch(isBatch);
            amqpTemplate.convertAndSend("detection.direct", "detection.task", JSON.toJSONString(message));
        }

        String totalKey = buildTotalKey(batchId);
        String finishedKey = buildFinishedKey(batchId);
        stringRedisTemplate.opsForValue().set(totalKey, String.valueOf(files.size()), 1, TimeUnit.DAYS);
        stringRedisTemplate.opsForValue().set(finishedKey, "0", 1, TimeUnit.DAYS);

        return Result.success(batchId);
    }

    @GetMapping("/result/{batchId}")
    public Result<DetectionResultResponse> getResult(@PathVariable String batchId) {
        DetectTask task = detectTaskMapper.selectOne(
                new LambdaQueryWrapper<DetectTask>().eq(DetectTask::getBatchId, batchId));
        if (task == null) {
            return Result.fail(404, "任务不存在");
        }

        int totalCount = task.getTotalCount() == null ? 0 : task.getTotalCount();
        int finishedCount = getFinishedCount(batchId, task);
        int progress = totalCount > 0 ? (int) Math.min(100, Math.round(finishedCount * 100.0 / totalCount)) : 0;

        DetectionResultResponse response = new DetectionResultResponse();
        response.setStatus(task.getStatus());
        response.setProgress(progress);
        response.setTotalCount(totalCount);
        response.setFinishedCount(finishedCount);

        boolean isBatch = totalCount > 1 || StringUtils.hasText(task.getNotifyEmail());
        if (!isBatch && "COMPLETED".equalsIgnoreCase(task.getStatus())) {
            DetectFileRecord record = detectFileRecordMapper.selectOne(
                    new LambdaQueryWrapper<DetectFileRecord>().eq(DetectFileRecord::getTaskId, task.getId()));
            if (record != null) {
                DetectionFileResult fileResult = new DetectionFileResult();
                fileResult.setFileName(record.getFileName());
                fileResult.setResultRgbUrl(record.getResultRgbUrl());
                fileResult.setResultIrUrl(record.getResultIrUrl());
                fileResult.setResultFusionUrl(record.getResultFusionUrl());
                fileResult.setJsonResultUrl(record.getJsonResultUrl());
                fileResult.setDetectCount(record.getDetectCount());
                response.setFileResult(fileResult);
            }
        }

        return Result.success(response);
    }

    private int getFinishedCount(String batchId, DetectTask task) {
        String finishedKey = buildFinishedKey(batchId);
        String finishedValue = stringRedisTemplate.opsForValue().get(finishedKey);
        if (StringUtils.hasText(finishedValue)) {
            try {
                return Integer.parseInt(finishedValue);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        int successCount = task.getSuccessCount() == null ? 0 : task.getSuccessCount();
        int failCount = task.getFailCount() == null ? 0 : task.getFailCount();
        return successCount + failCount;
    }

    private String buildTotalKey(String batchId) {
        return "task:" + batchId + ":total";
    }

    private String buildFinishedKey(String batchId) {
        return "task:" + batchId + ":finished";
    }
}
