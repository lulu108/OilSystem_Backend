package com.backend.detection.infrastructure.messaging;

import com.alibaba.fastjson2.JSON;
import com.backend.detection.mq.DetectionMailMessage;
import com.backend.detection.mq.DetectionTaskMessage;
import com.backend.detection.mq.DetectionZipMessage;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;

@Component
public class DetectionMessagePublisher {

    private final AmqpTemplate amqpTemplate;

    public DetectionMessagePublisher(AmqpTemplate amqpTemplate) {
        this.amqpTemplate = amqpTemplate;
    }

    public void publishTask(DetectionTaskMessage message) {
        amqpTemplate.convertAndSend("detection.direct", "detection.task", JSON.toJSONString(message));
    }

    public void publishZip(DetectionZipMessage message) {
        amqpTemplate.convertAndSend("detection.direct", "detection.zip", JSON.toJSONString(message));
    }

    public void publishMail(DetectionMailMessage message) {
        amqpTemplate.convertAndSend("detection.direct", "detection.mail", JSON.toJSONString(message));
    }
}
