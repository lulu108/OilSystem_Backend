package com.backend.account.infrastructure.messaging;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class VerifyCodeSender {

    private final AmqpTemplate amqpTemplate;
    private final boolean mailEnabled;

    public VerifyCodeSender(ObjectProvider<AmqpTemplate> amqpTemplateProvider,
                            @Value("${oilfield.mail-enabled:false}") boolean mailEnabled) {
        this.amqpTemplate = amqpTemplateProvider.getIfAvailable();
        this.mailEnabled = mailEnabled;
    }

    public void send(String type, String email, int code) {
        if (!mailEnabled || amqpTemplate == null) {
            System.out.println("Demo verification code for " + email + ": " + code);
            return;
        }
        amqpTemplate.convertAndSend("mail", Map.of(
                "type", type,
                "email", email,
                "code", code
        ));
    }
}
