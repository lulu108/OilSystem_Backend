package com.backend.detection.application;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.backend.detection.application.dto.DetectionPythonRequest;
import com.backend.detection.application.dto.DetectionPythonResponse;
import com.backend.detection.application.dto.DetectionPythonResponseData;
import com.backend.detection.domain.model.DetectFileRecord;
import com.backend.detection.domain.model.DetectTask;
import com.backend.detection.infrastructure.messaging.DetectionMessagePublisher;
import com.backend.detection.infrastructure.persistence.mapper.DetectFileRecordMapper;
import com.backend.detection.infrastructure.persistence.mapper.DetectTaskMapper;
import com.backend.detection.infrastructure.progress.TaskProgressCache;
import com.backend.detection.infrastructure.python.PythonDetectionGateway;
import com.backend.detection.mq.DetectionTaskMessage;
import com.backend.detection.mq.DetectionZipMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DetectionExecutionApplicationService {

    private final PythonDetectionGateway pythonDetectionGateway;
    private final DetectFileRecordMapper detectFileRecordMapper;
    private final DetectTaskMapper detectTaskMapper;
    private final TaskProgressCache taskProgressCache;
    private final DetectionMessagePublisher detectionMessagePublisher;

    public DetectionExecutionApplicationService(PythonDetectionGateway pythonDetectionGateway,
                                                DetectFileRecordMapper detectFileRecordMapper,
                                                DetectTaskMapper detectTaskMapper,
                                                TaskProgressCache taskProgressCache,
                                                DetectionMessagePublisher detectionMessagePublisher) {
        this.pythonDetectionGateway = pythonDetectionGateway;
        this.detectFileRecordMapper = detectFileRecordMapper;
        this.detectTaskMapper = detectTaskMapper;
        this.taskProgressCache = taskProgressCache;
        this.detectionMessagePublisher = detectionMessagePublisher;
    }

    public void handle(DetectionTaskMessage message) {
        if (message == null || message.getRecordId() == null || message.getTaskId() == null) {
            return;
        }

        String pythonUrl = pythonDetectionGateway.resolvePythonUrl(message.getModeType());
        if (!StringUtils.hasText(pythonUrl)) {
            updateRecordFailure(message.getRecordId(), "Python服务地址未配置");
            incrementTaskCount(message.getTaskId(), false);
            completeIfFinished(message);
            return;
        }

        DetectionPythonRequest request = new DetectionPythonRequest();
        request.setModeType(message.getModeType());
        request.setMediaType(message.getMediaType());
        request.setRgbUrl(message.getRgbUrl());
        request.setIrUrl(message.getIrUrl());

        boolean success = false;
        String errorMessage = null;
        DetectionPythonResponseData responseData = null;

        try {
            DetectionPythonResponse response = pythonDetectionGateway.detect(request);
            if (response != null && Integer.valueOf(200).equals(response.getCode()) && response.getData() != null) {
                responseData = response.getData();
                success = true;
            } else {
                errorMessage = response == null ? "Python无响应" : "Python返回异常";
            }
        } catch (Exception ex) {
            errorMessage = ex.getMessage();
        }

        if (success) {
            updateRecordSuccess(message.getRecordId(), responseData);
        } else {
            updateRecordFailure(message.getRecordId(), errorMessage);
        }

        incrementTaskCount(message.getTaskId(), success);
        completeIfFinished(message);
    }

    private void updateRecordSuccess(Long recordId, DetectionPythonResponseData data) {
        LambdaUpdateWrapper<DetectFileRecord> update = new LambdaUpdateWrapper<>();
        update.eq(DetectFileRecord::getId, recordId)
                .set(DetectFileRecord::getStatus, "SUCCESS")
                .set(DetectFileRecord::getResultRgbUrl, data.getResultRgbUrl())
                .set(DetectFileRecord::getResultIrUrl, data.getResultIrUrl())
                .set(DetectFileRecord::getResultFusionUrl, data.getResultFusionUrl())
                .set(DetectFileRecord::getJsonResultUrl, data.getJsonResultUrl())
                .set(DetectFileRecord::getDetectCount, data.getDetectCount())
                .set(DetectFileRecord::getErrorMsg, null);
        detectFileRecordMapper.update(null, update);
    }

    private void updateRecordFailure(Long recordId, String errorMessage) {
        LambdaUpdateWrapper<DetectFileRecord> update = new LambdaUpdateWrapper<>();
        update.eq(DetectFileRecord::getId, recordId)
                .set(DetectFileRecord::getStatus, "FAILED")
                .set(DetectFileRecord::getErrorMsg, errorMessage);
        detectFileRecordMapper.update(null, update);
    }

    private void incrementTaskCount(Integer taskId, boolean success) {
        LambdaUpdateWrapper<DetectTask> update = new LambdaUpdateWrapper<>();
        update.eq(DetectTask::getId, taskId)
                .setSql(success ? "success_count = success_count + 1" : "fail_count = fail_count + 1");
        detectTaskMapper.update(null, update);
    }

    private void completeIfFinished(DetectionTaskMessage message) {
        Long finished = taskProgressCache.incrementFinished(message.getBatchId());
        int total = taskProgressCache.getTotal(message.getBatchId());
        if (total > 0 && finished != null && finished >= total) {
            finalizeTask(message);
        }
    }

    private void finalizeTask(DetectionTaskMessage message) {
        DetectTask task = detectTaskMapper.selectById(message.getTaskId());
        if (task == null) {
            return;
        }

        int successCount = task.getSuccessCount() == null ? 0 : task.getSuccessCount();
        int failCount = task.getFailCount() == null ? 0 : task.getFailCount();
        int total = task.getTotalCount() == null ? 0 : task.getTotalCount();

        String status;
        if (successCount >= total && total > 0) {
            status = "COMPLETED";
        } else if (successCount == 0 && failCount > 0) {
            status = "FAILED";
        } else {
            status = "PARTIAL";
        }

        LambdaUpdateWrapper<DetectTask> update = new LambdaUpdateWrapper<>();
        update.eq(DetectTask::getId, task.getId())
                .set(DetectTask::getStatus, status)
                .set(DetectTask::getSuccessCount, successCount)
                .set(DetectTask::getFailCount, failCount);
        detectTaskMapper.update(null, update);

        if (Boolean.TRUE.equals(message.getIsBatch())) {
            DetectionZipMessage zipMessage = new DetectionZipMessage();
            zipMessage.setTaskId(task.getId());
            zipMessage.setNotifyEmail(task.getNotifyEmail());
            detectionMessagePublisher.publishZip(zipMessage);
        }
    }
}
