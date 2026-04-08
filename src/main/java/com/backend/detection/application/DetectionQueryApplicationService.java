package com.backend.detection.application;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.backend.detection.controller.response.DetectionFileResult;
import com.backend.detection.controller.response.DetectionResultResponse;
import com.backend.detection.domain.model.DetectFileRecord;
import com.backend.detection.domain.model.DetectTask;
import com.backend.detection.domain.repository.DetectFileRecordRepository;
import com.backend.detection.domain.repository.DetectTaskRepository;
import com.backend.detection.infrastructure.progress.TaskProgressCache;
import com.backend.report.application.TaskSummaryGenerator;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class DetectionQueryApplicationService {

    private final DetectTaskRepository detectTaskRepository;
    private final DetectFileRecordRepository detectFileRecordRepository;
    private final TaskProgressCache taskProgressCache;
    private final TaskSummaryGenerator taskSummaryGenerator;

    public DetectionQueryApplicationService(DetectTaskRepository detectTaskRepository,
                                            DetectFileRecordRepository detectFileRecordRepository,
                                            TaskProgressCache taskProgressCache,
                                            TaskSummaryGenerator taskSummaryGenerator) {
        this.detectTaskRepository = detectTaskRepository;
        this.detectFileRecordRepository = detectFileRecordRepository;
        this.taskProgressCache = taskProgressCache;
        this.taskSummaryGenerator = taskSummaryGenerator;
    }

    public DetectionResultResponse getResult(String batchId) {
        DetectTask task = detectTaskRepository.findByBatchId(batchId);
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
            DetectFileRecord record = detectFileRecordRepository.findFirstByTaskId(task.getId());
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
        return detectTaskRepository.pageByAccountId(accountId, pageNum, pageSize);
    }

    public IPage<DetectTask> getAllTasks(Integer pageNum, Integer pageSize) {
        return detectTaskRepository.pageAll(pageNum, pageSize);
    }

    public List<DetectFileRecord> getRecordsByTaskId(Integer taskId) {
        return detectFileRecordRepository.listByTaskIdOrderByCreateTimeDesc(taskId);
    }

    public String getSummaryFileByTaskId(Integer taskId) {
        return taskSummaryGenerator.generateSummary(taskId);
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
