package com.backend.detection.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Detection module RabbitMQ configuration.
 */
@Configuration
@ConditionalOnProperty(prefix = "oilfield", name = "mq-enabled", havingValue = "true")
public class DetectionRabbitConfig {

    @Bean
    public Queue detectionTaskQueue() {
        return new Queue("detection.task.queue", true, false, false, null);
    }

    @Bean
    public Queue detectionZipQueue() {
        return new Queue("detection.zip.queue", true, false, false, null);
    }

    @Bean
    public Queue detectionMailQueue() {
        return new Queue("detection.mail.queue", true, false, false, null);
    }

    @Bean
    public DirectExchange detectionDirectExchange() {
        return new DirectExchange("detection.direct");
    }

    @Bean
    public Binding detectionTaskBinding(Queue detectionTaskQueue, DirectExchange detectionDirectExchange) {
        return BindingBuilder.bind(detectionTaskQueue).to(detectionDirectExchange).with("detection.task");
    }

    @Bean
    public Binding detectionZipBinding(Queue detectionZipQueue, DirectExchange detectionDirectExchange) {
        return BindingBuilder.bind(detectionZipQueue).to(detectionDirectExchange).with("detection.zip");
    }

    @Bean
    public Binding detectionMailBinding(Queue detectionMailQueue, DirectExchange detectionDirectExchange) {
        return BindingBuilder.bind(detectionMailQueue).to(detectionDirectExchange).with("detection.mail");
    }
}
