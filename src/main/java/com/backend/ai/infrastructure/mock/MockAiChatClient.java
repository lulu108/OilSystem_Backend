package com.backend.ai.infrastructure.mock;

import com.backend.ai.domain.service.AiChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.function.Consumer;

@Component
@ConditionalOnProperty(prefix = "oilfield", name = "dify-enabled", havingValue = "false", matchIfMissing = true)
public class MockAiChatClient implements AiChatClient {

    private static final String DEMO_MESSAGE = "演示模式：Dify 未启用，当前返回模拟 AI 回复。";

    @Override
    public String sendChatMessage(String query, String botName) {
        return DEMO_MESSAGE;
    }

    @Override
    public void sendChatMessageStream(String query,
                                      String botName,
                                      String imageUrl,
                                      SseEmitter emitter,
                                      Consumer<String> onCompletion) {
        try {
            String payload = "{\"answer\":\"" + DEMO_MESSAGE + "\"}";
            emitter.send(payload);
            if (onCompletion != null) {
                onCompletion.accept(DEMO_MESSAGE);
            }
            emitter.complete();
        } catch (IOException ex) {
            emitter.completeWithError(ex);
        }
    }
}
