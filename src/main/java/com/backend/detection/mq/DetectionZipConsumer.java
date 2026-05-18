package com.backend.detection.mq;

import com.alibaba.fastjson2.JSON;
import com.backend.detection.application.DetectionDeliveryApplicationService;
import com.backend.detection.mq.DetectionZipMessage;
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
@RabbitListener(queues = "detection.zip.queue")
public class DetectionZipConsumer {

    private final DetectionDeliveryApplicationService detectionDeliveryApplicationService;

    @RabbitHandler
    public void handleMessage(String payload) {
        DetectionZipMessage message = JSON.parseObject(payload, DetectionZipMessage.class);
        if (message == null || message.getTaskId() == null) {
            log.warn("Detection zip message is invalid: {}", payload);
            return;
        }
        detectionDeliveryApplicationService.handleZipBuild(message);
    }
}
