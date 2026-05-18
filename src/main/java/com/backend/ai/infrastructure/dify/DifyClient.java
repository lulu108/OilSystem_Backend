package com.backend.ai.infrastructure.dify;

import com.backend.ai.config.DifyConfig;
import com.backend.ai.domain.service.AiChatClient;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Dify AI 客户端
 *
 * @author tyuou2
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "oilfield", name = "dify-enabled", havingValue = "true")
public class DifyClient implements AiChatClient {
    private final DifyConfig config;
    private final String responseMode = "streaming";
    private final String user = "linxii";

    private static final OkHttpClient OK_HTTP_CLIENT;
    private static final ObjectMapper OBJECT_MAPPER;
    private static final MediaType JSON_MEDIA_TYPE;

    static {
        OK_HTTP_CLIENT = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
        OBJECT_MAPPER = new ObjectMapper();
        JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");
    }

    /**
     * 同步发送消息（对外签名不变，调用方无需修改）
     */
    /**
     * 同步发送消息（内部调用流式方法，对外签名不变）
     */
    @Override
    public String sendChatMessage(String query, String botName) {
        DifyConfig.BotConfig botConfig = config.getBot(botName);
        if (botConfig == null) {
            throw new IllegalArgumentException("未找到对应的Bot配置: " + botName);
        }

        // 1. 准备同步工具：等待异步流式完成、存储结果、存储异常
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> resultRef = new AtomicReference<>();
        AtomicReference<Throwable> errorRef = new AtomicReference<>();

        // 2. 创建一个“空”的 SseEmitter（不需要实际向前端发送数据，仅用于适配流式方法签名）
        SseEmitter dummyEmitter = new SseEmitter(Long.MAX_VALUE) {
            @Override
            public void send(Object object) throws IOException {
                // 重写 send 方法，不做任何实际发送操作
            }
            @Override
            public void send(SseEventBuilder builder) throws IOException {
                // 重写 send 方法，不做任何实际发送操作
            }
        };

        // 3. 调用已验证正常的 sendChatMessageStream
        sendChatMessageStream(query, botName, null, dummyEmitter, fullAnswer -> {
            // 流式完成回调：保存结果并释放锁
            resultRef.set(fullAnswer);
            latch.countDown();
        });

        // 4. 监听 dummyEmitter 的异常（处理网络错误、API错误等）
        dummyEmitter.onTimeout(() -> {
            errorRef.set(new IOException("调用 Dify 超时"));
            latch.countDown();
        });
        dummyEmitter.onError(throwable -> {
            errorRef.set(throwable);
            latch.countDown();
        });
        dummyEmitter.onCompletion(latch::countDown);

        // 5. 等待流式处理完成
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("调用 Dify 被中断", e);
        }

        // 6. 检查异常并返回结果
        if (errorRef.get() != null) {
            throw new RuntimeException("调用 Dify 失败", errorRef.get());
        }
        return resultRef.get();
    }

    /**
     * 流式发送消息（对外签名不变，调用方无需修改）
     */
    @Override
    public void sendChatMessageStream(String query, String botName, String imageUrl, SseEmitter emitter, java.util.function.Consumer<String> onCompletion) {
        DifyConfig.BotConfig botConfig = config.getBot(botName);
        if (botConfig == null) {
            emitter.completeWithError(new IllegalArgumentException("未找到对应的Bot配置: " + botName));
            return;
        }

        // 1. 安全构建 JSON（解决图片 URL 特殊字符问题）
        Map<String, Object> requestBodyMap = new HashMap<>();
        requestBodyMap.put("inputs", new HashMap<>());
        requestBodyMap.put("query", query);
        requestBodyMap.put("response_mode", responseMode);
        requestBodyMap.put("conversation_id", "");
        requestBodyMap.put("user", user);

        // 动态构建 files 数组
        Object files;
        if (imageUrl!= null &&!imageUrl.isEmpty()) {
            Map<String, String> fileMap = new HashMap<>();
            fileMap.put("type", "image");
            fileMap.put("transfer_method", "remote_url");
            fileMap.put("url", imageUrl);
            files = new Object[]{fileMap};
        } else {
            files = new Object[0];
        }
        requestBodyMap.put("files", files);

        String jsonBody;
        try {
            jsonBody = OBJECT_MAPPER.writeValueAsString(requestBodyMap);
            System.out.println("请求Dify的JSON Body: " + jsonBody);
        } catch (JsonProcessingException e) {
            emitter.completeWithError(new RuntimeException("请求体JSON序列化失败", e));
            return;
        }

        // 2. 复用全局 OkHttpClient
        Request request = new Request.Builder()
                .url(botConfig.getUrl())
                .addHeader("Authorization", "Bearer " + botConfig.getApiKey())
                .post(RequestBody.create(jsonBody, JSON_MEDIA_TYPE))
                .build();

        OK_HTTP_CLIENT.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                emitter.completeWithError(e);
            }

            @Override
            public void onResponse(Call call, Response response) {
                try (ResponseBody body = response.body()) {
                    if (body == null) {
                        emitter.complete();
                        return;
                    }

                    BufferedReader reader = new BufferedReader(new InputStreamReader(body.byteStream()));
                    String line;
                    String currentEvent = null;
                    StringBuilder dataBuf = new StringBuilder();
                    StringBuilder fullAnswer = new StringBuilder();

                    while ((line = reader.readLine())!= null) {
                        String trimmed = line.trim();

                        if (trimmed.isEmpty()) {
                            if (dataBuf.length() > 0 &&!"ping".equalsIgnoreCase(currentEvent)) {
                                String payload = dataBuf.toString();
                                try {
                                    emitter.send(payload);
                                    // 聚合完整回答
                                    try {
                                        JsonNode node = OBJECT_MAPPER.readTree(payload);
                                        if (node.has("answer")) {
                                            fullAnswer.append(node.get("answer").asText());
                                        }
                                    } catch (Exception ignored) {}
                                } catch (IllegalStateException ise) {
                                    break; // 连接已断开
                                } catch (IOException e) {
                                    emitter.completeWithError(e);
                                    return;
                                }
                            }
                            currentEvent = null;
                            dataBuf.setLength(0);
                            continue;
                        }

                        if (trimmed.startsWith("event:")) {
                            currentEvent = trimmed.substring(6).trim();
                            continue;
                        }

                        if (trimmed.startsWith("data:")) {
                            String part = trimmed.substring(5).trim();
                            if (dataBuf.length() > 0) {
                                dataBuf.append('\n');
                            }
                            dataBuf.append(part);
                        }
                    }

                    // 处理剩余数据
                    if (dataBuf.length() > 0 &&!"ping".equalsIgnoreCase(currentEvent)) {
                        String payload = dataBuf.toString();
                        try {
                            emitter.send(payload);
                            try {
                                JsonNode node = OBJECT_MAPPER.readTree(payload);
                                if (node.has("answer")) {
                                    fullAnswer.append(node.get("answer").asText());
                                }
                            } catch (Exception ignored) {}
                        } catch (IOException e) {
                            emitter.completeWithError(e);
                            return;
                        }
                    }

                    if (onCompletion!= null) {
                        onCompletion.accept(fullAnswer.toString());
                    }

                    emitter.complete();
                } catch (Exception e) {
                    emitter.completeWithError(e);
                }
            }
        });
    }
}
