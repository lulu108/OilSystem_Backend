package com.backend.ai.domain.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.function.Consumer;

public interface AiChatClient {

    String sendChatMessage(String query, String botName);

    void sendChatMessageStream(String query,
                               String botName,
                               String imageUrl,
                               SseEmitter emitter,
                               Consumer<String> onCompletion);
}
