package com.backend.detection.infrastructure.messaging;

import com.alibaba.fastjson2.JSON;
import com.backend.detection.mq.DetectionMailMessage;
import com.backend.detection.mq.DetectionTaskMessage;
import com.backend.detection.mq.DetectionZipMessage;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DetectionMessagePublisher {

    private final AmqpTemplate amqpTemplate;
    private final boolean mqEnabled;
    private final boolean mailEnabled;

    public DetectionMessagePublisher(ObjectProvider<AmqpTemplate> amqpTemplateProvider,
                                     @Value("${oilfield.mq-enabled:false}") boolean mqEnabled,
                                     @Value("${oilfield.mail-enabled:false}") boolean mailEnabled) {
        this.amqpTemplate = amqpTemplateProvider.getIfAvailable();
        this.mqEnabled = mqEnabled;
        this.mailEnabled = mailEnabled;
    }

    public void publishTask(DetectionTaskMessage message) {
        if (!mqEnabled || amqpTemplate == null) {
            return;
        }
        amqpTemplate.convertAndSend("detection.direct", "detection.task", JSON.toJSONString(message));
    }

    public void publishZip(DetectionZipMessage message) {
        if (!mqEnabled || amqpTemplate == null) {
            return;
        }
        amqpTemplate.convertAndSend("detection.direct", "detection.zip", JSON.toJSONString(message));
    }

    public void publishMail(DetectionMailMessage message) {
        if (!mailEnabled || amqpTemplate == null) {
            return;
        }
        amqpTemplate.convertAndSend("detection.direct", "detection.mail", JSON.toJSONString(message));
    }
}
