package com.backend.detection.application;

import com.backend.detection.config.DetectionProperties;
import com.backend.detection.controller.request.DetectionFileInfo;
import com.backend.detection.controller.request.DetectionSubmitRequest;
import com.backend.detection.domain.model.DetectFileRecord;
import com.backend.detection.domain.model.DetectTask;
import com.backend.detection.domain.repository.DetectFileRecordRepository;
import com.backend.detection.domain.repository.DetectTaskRepository;
import com.backend.detection.infrastructure.messaging.DetectionMessagePublisher;
import com.backend.detection.infrastructure.progress.TaskProgressCache;
import com.backend.detection.mq.DetectionTaskMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
public class DetectionTaskApplicationService {

    private final DetectTaskRepository detectTaskRepository;
    private final DetectFileRecordRepository detectFileRecordRepository;
    private final DetectionMessagePublisher detectionMessagePublisher;
    private final TaskProgressCache taskProgressCache;
    private final DetectionProperties detectionProperties;

    public DetectionTaskApplicationService(DetectTaskRepository detectTaskRepository,
                                           DetectFileRecordRepository detectFileRecordRepository,
                                           DetectionMessagePublisher detectionMessagePublisher,
                                           TaskProgressCache taskProgressCache,
                                           DetectionProperties detectionProperties) {
        this.detectTaskRepository = detectTaskRepository;
        this.detectFileRecordRepository = detectFileRecordRepository;
        this.detectionMessagePublisher = detectionMessagePublisher;
        this.taskProgressCache = taskProgressCache;
        this.detectionProperties = detectionProperties;
    }

    public String validateSubmitRequest(DetectionSubmitRequest request) {
        if (request == null || request.getFiles() == null || request.getFiles().isEmpty()) {
            return "鏂囦欢鍒楄〃涓嶈兘涓虹┖";
        }
        if (!StringUtils.hasText(request.getModeType())) {
            return "modeType涓嶈兘涓虹┖";
        }
        boolean isBatch = request.getFiles().size() > 1;
        if (isBatch && !StringUtils.hasText(request.getNotifyEmail())) {
            return "鎵归噺浠诲姟蹇呴』鎻愪緵閫氱煡閭";
        }
        Integer batchMax = detectionProperties.getBatchMax();
        if (batchMax != null && request.getFiles().size() > batchMax) {
            return "鎵归噺浠诲姟瓒呭嚭鏈€澶ф暟閲忛檺鍒?";
        }
        return null;
    }

    public String submitTask(DetectionSubmitRequest request) {
        List<DetectionFileInfo> files = request.getFiles();
        boolean isBatch = files.size() > 1;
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
        detectTaskRepository.save(task);

        for (DetectionFileInfo file : files) {
            DetectFileRecord record = new DetectFileRecord();
            record.setTaskId(task.getId());
            record.setFileName(file.getFileName());
            record.setMediaType(file.getMediaType());

            String rgbUrl = normalizeUrl(file.getRgbUrl());
            String irUrl = normalizeUrl(file.getIrUrl());
            record.setOriginalRgbUrl(rgbUrl);
            record.setOriginalIrUrl(irUrl);
            record.setStatus("PROCESSING");
            detectFileRecordRepository.save(record);

            DetectionTaskMessage message = new DetectionTaskMessage();
            message.setRecordId(record.getId());
            message.setTaskId(task.getId());
            message.setBatchId(batchId);
            message.setModeType(request.getModeType());
            message.setMediaType(file.getMediaType());
            message.setRgbUrl(rgbUrl);
            message.setIrUrl(irUrl);
            message.setIsBatch(isBatch);
            detectionMessagePublisher.publishTask(message);
        }

        taskProgressCache.initialize(batchId, files.size());
        return batchId;
    }

    private String normalizeUrl(String url) {
        if (url != null && url.contains("?")) {
            return url.substring(0, url.indexOf('?'));
        }
        return url;
    }
}
