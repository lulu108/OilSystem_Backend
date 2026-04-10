package com.backend.account.infrastructure.messaging;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class VerifyCodeSender {

    private final AmqpTemplate amqpTemplate;

    public VerifyCodeSender(AmqpTemplate amqpTemplate) {
        this.amqpTemplate = amqpTemplate;
    }

    public void send(String type, String email, int code) {
        amqpTemplate.convertAndSend("mail", Map.of(
                "type", type,
                "email", email,
                "code", code
        ));
    }
}
