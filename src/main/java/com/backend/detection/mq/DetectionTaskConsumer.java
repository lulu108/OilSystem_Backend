package com.backend.detection.mq;

import com.alibaba.fastjson2.JSON;
import com.backend.detection.application.DetectionExecutionApplicationService;
import com.backend.detection.mq.DetectionTaskMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "oilfield", name = "mq-enabled", havingValue = "true")
@RabbitListener(queues = "detection.task.queue")
public class DetectionTaskConsumer {

    private final DetectionExecutionApplicationService detectionExecutionApplicationService;

    @RabbitHandler
    public void handleMessage(String payload) {
        DetectionTaskMessage message = JSON.parseObject(payload, DetectionTaskMessage.class);
        if (message == null || message.getRecordId() == null || message.getTaskId() == null) {
            log.warn("Detection task message is invalid: {}", payload);
            return;
        }
        detectionExecutionApplicationService.handle(message);
    }
}
