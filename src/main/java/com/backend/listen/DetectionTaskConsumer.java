package com.backend.listen;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.backend.config.DetectionProperties;
import com.backend.entity.DetectFileRecord;
import com.backend.entity.DetectTask;
import com.backend.entity.dto.DetectionPythonRequest;
import com.backend.entity.dto.DetectionPythonResponse;
import com.backend.entity.dto.DetectionPythonResponseData;
import com.backend.mapper.DetectFileRecordMapper;
import com.backend.mapper.DetectTaskMapper;
import com.backend.mq.DetectionTaskMessage;
import com.backend.mq.DetectionZipMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RabbitListener(queues = "detection.task.queue")
public class DetectionTaskConsumer {

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private DetectFileRecordMapper detectFileRecordMapper;

    @Resource
    private DetectTaskMapper detectTaskMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private AmqpTemplate amqpTemplate;

    @Resource
    private DetectionProperties detectionProperties;

    @RabbitHandler
    public void handleMessage(String payload) {
        DetectionTaskMessage message = JSON.parseObject(payload, DetectionTaskMessage.class);
        if (message == null || message.getRecordId() == null || message.getTaskId() == null) {
            log.warn("Detection task message is invalid: {}", payload);
            return;
        }

        String pythonUrl = resolvePythonUrl(message.getModeType());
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
            DetectionPythonResponse response = restTemplate.postForObject(pythonUrl, request, DetectionPythonResponse.class);
            if (response != null && Integer.valueOf(200).equals(response.getCode())) {
                responseData = response.getData();
                if (responseData != null) {
                    success = true;
                } else {
                    errorMessage = "Python返回data为空";
                }
            } else {
                errorMessage = response == null ? "Python无响应" : "Python返回code异常";
            }
        } catch (Exception ex) {
            errorMessage = ex.getMessage();
            log.error("Detection task failed", ex);
        }

        if (success) {
            updateRecordSuccess(message.getRecordId(), responseData);
        } else {
            updateRecordFailure(message.getRecordId(), errorMessage);
        }

        incrementTaskCount(message.getTaskId(), success);
        completeIfFinished(message);
    }

    private String resolvePythonUrl(String modeType) {
        if (modeType != null && modeType.equalsIgnoreCase("FUSION")) {
            return detectionProperties.getPython().getFusionUrl();
        }
        return detectionProperties.getPython().getRgbUrl();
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
        String totalKey = buildTotalKey(message.getBatchId());
        String finishedKey = buildFinishedKey(message.getBatchId());
        Long finished = stringRedisTemplate.opsForValue().increment(finishedKey);
        String totalValue = stringRedisTemplate.opsForValue().get(totalKey);
        int total = 0;
        if (StringUtils.hasText(totalValue)) {
            try {
                total = Integer.parseInt(totalValue);
            } catch (NumberFormatException ignored) {
                total = 0;
            }
        }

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
            amqpTemplate.convertAndSend("detection.direct", "detection.zip", JSON.toJSONString(zipMessage));
        }
    }

    private String buildTotalKey(String batchId) {
        return "task:" + batchId + ":total";
    }

    private String buildFinishedKey(String batchId) {
        return "task:" + batchId + ":finished";
    }
}
