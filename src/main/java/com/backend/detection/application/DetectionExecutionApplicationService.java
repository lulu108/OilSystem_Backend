package com.backend.detection.application;

import com.backend.detection.application.dto.DetectionPythonRequest;
import com.backend.detection.application.dto.DetectionPythonResponse;
import com.backend.detection.application.dto.DetectionPythonResponseData;
import com.backend.detection.domain.model.DetectTask;
import com.backend.detection.domain.repository.DetectFileRecordRepository;
import com.backend.detection.domain.repository.DetectTaskRepository;
import com.backend.detection.infrastructure.messaging.DetectionMessagePublisher;
import com.backend.detection.infrastructure.progress.TaskProgressCache;
import com.backend.detection.infrastructure.python.PythonDetectionGateway;
import com.backend.detection.mq.DetectionTaskMessage;
import com.backend.detection.mq.DetectionZipMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DetectionExecutionApplicationService {

    private final PythonDetectionGateway pythonDetectionGateway;
    private final DetectFileRecordRepository detectFileRecordRepository;
    private final DetectTaskRepository detectTaskRepository;
    private final TaskProgressCache taskProgressCache;
    private final DetectionMessagePublisher detectionMessagePublisher;

    public DetectionExecutionApplicationService(PythonDetectionGateway pythonDetectionGateway,
                                                DetectFileRecordRepository detectFileRecordRepository,
                                                DetectTaskRepository detectTaskRepository,
                                                TaskProgressCache taskProgressCache,
                                                DetectionMessagePublisher detectionMessagePublisher) {
        this.pythonDetectionGateway = pythonDetectionGateway;
        this.detectFileRecordRepository = detectFileRecordRepository;
        this.detectTaskRepository = detectTaskRepository;
        this.taskProgressCache = taskProgressCache;
        this.detectionMessagePublisher = detectionMessagePublisher;
    }

    public void handle(DetectionTaskMessage message) {
        if (message == null || message.getRecordId() == null || message.getTaskId() == null) {
            return;
        }

        String pythonUrl = pythonDetectionGateway.resolvePythonUrl(message.getModeType());
        if (!StringUtils.hasText(pythonUrl)) {
            detectFileRecordRepository.updateFailure(message.getRecordId(), "Python鏈嶅姟鍦板潃鏈厤缃?");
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
                errorMessage = response == null ? "Python鏃犲搷搴?" : "Python杩斿洖寮傚父";
            }
        } catch (Exception ex) {
            errorMessage = ex.getMessage();
        }

        if (success) {
            detectFileRecordRepository.updateSuccess(message.getRecordId(), responseData);
        } else {
            detectFileRecordRepository.updateFailure(message.getRecordId(), errorMessage);
        }

        incrementTaskCount(message.getTaskId(), success);
        completeIfFinished(message);
    }

    private void incrementTaskCount(Integer taskId, boolean success) {
        if (success) {
            detectTaskRepository.incrementSuccessCount(taskId);
        } else {
            detectTaskRepository.incrementFailCount(taskId);
        }
    }

    private void completeIfFinished(DetectionTaskMessage message) {
        Long finished = taskProgressCache.incrementFinished(message.getBatchId());
        int total = taskProgressCache.getTotal(message.getBatchId());
        if (total > 0 && finished != null && finished >= total) {
            finalizeTask(message);
        }
    }

    private void finalizeTask(DetectionTaskMessage message) {
        DetectTask task = detectTaskRepository.findById(message.getTaskId());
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

        detectTaskRepository.updateStatusAndCounts(task.getId(), status, successCount, failCount);

        if (Boolean.TRUE.equals(message.getIsBatch())) {
            DetectionZipMessage zipMessage = new DetectionZipMessage();
            zipMessage.setTaskId(task.getId());
            zipMessage.setNotifyEmail(task.getNotifyEmail());
            detectionMessagePublisher.publishZip(zipMessage);
        }
    }
}
