package com.backend.detection.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.backend.detection.domain.model.DetectFileRecord;
import com.backend.detection.domain.model.DetectTask;
import com.backend.detection.controller.response.DetectionFileResult;
import com.backend.detection.controller.response.DetectionResultResponse;
import com.backend.detection.infrastructure.persistence.mapper.DetectFileRecordMapper;
import com.backend.detection.infrastructure.persistence.mapper.DetectTaskMapper;
import com.backend.detection.infrastructure.progress.TaskProgressCache;
import com.backend.report.application.TaskSummaryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class DetectionQueryApplicationService {

    private final DetectTaskMapper detectTaskMapper;
    private final DetectFileRecordMapper detectFileRecordMapper;
    private final TaskProgressCache taskProgressCache;
    private final TaskSummaryService taskSummaryService;

    public DetectionQueryApplicationService(DetectTaskMapper detectTaskMapper,
                                            DetectFileRecordMapper detectFileRecordMapper,
                                            TaskProgressCache taskProgressCache,
                                            TaskSummaryService taskSummaryService) {
        this.detectTaskMapper = detectTaskMapper;
        this.detectFileRecordMapper = detectFileRecordMapper;
        this.taskProgressCache = taskProgressCache;
        this.taskSummaryService = taskSummaryService;
    }

    public DetectionResultResponse getResult(String batchId) {
        DetectTask task = detectTaskMapper.selectOne(
                new LambdaQueryWrapper<DetectTask>().eq(DetectTask::getBatchId, batchId)
        );
        if (task == null) {
            return null;
        }
        int totalCount = task.getTotalCount() == null ? 0 : task.getTotalCount();
        int finishedCount = resolveFinishedCount(batchId, task);
        int progress = totalCount > 0 ? (int) Math.min(100, Math.round(finishedCount * 100.0 / totalCount)) : 0;

        DetectionResultResponse response = new DetectionResultResponse();
        response.setStatus(task.getStatus());
        response.setProgress(progress);
        response.setTotalCount(totalCount);
        response.setFinishedCount(finishedCount);

        boolean isBatch = totalCount > 1 || StringUtils.hasText(task.getNotifyEmail());
        if (!isBatch && "COMPLETED".equalsIgnoreCase(task.getStatus())) {
            DetectFileRecord record = detectFileRecordMapper.selectOne(
                    new LambdaQueryWrapper<DetectFileRecord>().eq(DetectFileRecord::getTaskId, task.getId())
            );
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
        return response;
    }

    public IPage<DetectTask> getTasksByAccountId(Integer accountId, Integer pageNum, Integer pageSize) {
        Page<DetectTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DetectTask> queryWrapper = new LambdaQueryWrapper<DetectTask>()
                .eq(DetectTask::getAccountId, accountId)
                .orderByDesc(DetectTask::getCreateTime);
        return detectTaskMapper.selectPage(page, queryWrapper);
    }

    public IPage<DetectTask> getAllTasks(Integer pageNum, Integer pageSize) {
        Page<DetectTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DetectTask> queryWrapper = new LambdaQueryWrapper<DetectTask>()
                .orderByDesc(DetectTask::getCreateTime);
        return detectTaskMapper.selectPage(page, queryWrapper);
    }

    public List<DetectFileRecord> getRecordsByTaskId(Integer taskId) {
        return detectFileRecordMapper.selectList(new LambdaQueryWrapper<DetectFileRecord>()
                .eq(DetectFileRecord::getTaskId, taskId)
                .orderByDesc(DetectFileRecord::getCreateTime));
    }

    public String getSummaryFileByTaskId(Integer taskId) {
        return taskSummaryService.generateSummary(taskId);
    }

    private int resolveFinishedCount(String batchId, DetectTask task) {
        int cached = taskProgressCache.getFinished(batchId);
        if (cached > 0) {
            return cached;
        }
        int successCount = task.getSuccessCount() == null ? 0 : task.getSuccessCount();
        int failCount = task.getFailCount() == null ? 0 : task.getFailCount();
        return successCount + failCount;
    }
}
