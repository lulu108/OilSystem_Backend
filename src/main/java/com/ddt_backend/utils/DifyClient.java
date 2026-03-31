package com.ddt_backend.utils;

import com.ddt_backend.config.DifyConfig;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/**
 * Dify AI 客户端
 *
 * @author tyuou2
 */
@Component
@RequiredArgsConstructor
public class DifyClient {
    private final DifyConfig config;
    private final String responseMode = "streaming";
    private final String user = "linxii";

    public String sendChatMessage(String query, String botName) {
        DifyConfig.BotConfig botConfig = config.getBot(botName);
        if (botConfig == null) {
            throw new IllegalArgumentException("未找到对应的Bot配置: " + botName);
        }
        String jsonBody = String.format(
                "{" + "\"inputs\": {}," + "\"query\": \"%s\"," + "\"response_mode\": \"streaming\"," + "\"conversation_id\": \"\"," + "\"user\": \"abc-123\"," + "\"files\": []" + "}", query
        );
        okhttp3.MediaType json = okhttp3.MediaType.parse("application/json");
        RequestBody body = RequestBody.create(jsonBody, json);
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.SECONDS)
                .writeTimeout(0, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
        Request request = new Request.Builder()
                .url(botConfig.getUrl())
                .addHeader("Authorization", "Bearer " + botConfig.getApiKey())
                .post(body)
                .build();
        try (Response resp = client.newCall(request).execute()) {
            if (!resp.isSuccessful() || resp.body() == null) {
                throw new IOException("HTTP " + resp.code());
            }
            return resp.body().string();
        } catch (IOException e) {
            throw new RuntimeException("调用 Dify 失败", e);
        }
    }

    public void sendChatMessageStream(String query, String botName, String imageUrl, SseEmitter emitter, java.util.function.Consumer<String> onCompletion) {
        DifyConfig.BotConfig botConfig = config.getBot(botName);
        if (botConfig == null) {
            emitter.completeWithError(new IllegalArgumentException("未找到对应的Bot配置: " + botName));
            return;
        }
        OkHttpClient client = new OkHttpClient.Builder().connectTimeout(80, TimeUnit.SECONDS).readTimeout(0, TimeUnit.SECONDS).retryOnConnectionFailure(true).build();

        String filesPart = "";
        if (imageUrl != null && !imageUrl.isEmpty()) {
            filesPart = String.format(", \"files\": [{\"type\": \"image\", \"transfer_method\": \"remote_url\", \"url\": \"%s\"}]", imageUrl);
        } else {
            filesPart = ", \"files\": []";
        }

        System.out.println("请求Dify的JSON Body: " + String.format("{" + "\"inputs\": {}," + "\"query\": \"%s\"," + "\"response_mode\": \"%s\"," + "\"conversation_id\": \"\"," + "\"user\": \"%s\"%s" + "}",
                query, responseMode, user, filesPart));

        String jsonBody = String.format("{" + "\"inputs\": {}," + "\"query\": \"%s\"," + "\"response_mode\": \"%s\"," + "\"conversation_id\": \"\"," + "\"user\": \"%s\"%s" + "}",
                query, responseMode, user, filesPart);

        Request request = new Request.Builder()
                .url(botConfig.getUrl())
                .addHeader("Authorization", "Bearer " + botConfig.getApiKey())
                .post(RequestBody.create(jsonBody, okhttp3.MediaType.parse("application/json")))
                .build();

        client.newCall(request).enqueue(new Callback() {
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

                    while ((line = reader.readLine()) != null) {
                        String trimmed = line.trim();

                        if (trimmed.isEmpty()) {
                            if (dataBuf.length() > 0 && !"ping".equalsIgnoreCase(currentEvent)) {
                                String payload = dataBuf.toString();
                                try {
                                    emitter.send(payload);
                                    // 尝试解析 message 并聚合 answer
                                    try {
                                        com.fasterxml.jackson.databind.JsonNode node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(payload);
                                        if (node.has("answer")) {
                                            fullAnswer.append(node.get("answer").asText());
                                        }
                                    } catch (Exception ignored) {}
                                } catch (IllegalStateException ise) {
                                    break;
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
                            if (dataBuf.length() > 0){
                                dataBuf.append('\n');
                            }
                            dataBuf.append(part);
                            continue;
                        }
                    }

                    if (dataBuf.length() > 0 && !"ping".equalsIgnoreCase(currentEvent)) {
                        String payload = dataBuf.toString();
                        emitter.send(payload);
                        try {
                            com.fasterxml.jackson.databind.JsonNode node = new com.fasterxml.jackson.databind.ObjectMapper().readTree(payload);
                            if (node.has("answer")) {
                                fullAnswer.append(node.get("answer").asText());
                            }
                        } catch (Exception ignored) {}
                    }

                    if (onCompletion != null) {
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
