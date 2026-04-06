package com.backend.service.impl;

import com.backend.config.TaskSummaryProperties;
import com.backend.service.TaskAiAnalysisService;
import com.backend.utils.DifyClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

/**
 * 任务总结AI分析服务实现。
 *
 * @author tyuou2
 */
@Service
@RequiredArgsConstructor
public class TaskAiAnalysisServiceImpl implements TaskAiAnalysisService {

    private final DifyClient difyClient;
    private final TaskSummaryProperties summaryProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String analyzeImageScenes(String sceneJson, boolean multiScene) {
        String prompt = buildImagePrompt(sceneJson, multiScene);
        String response = difyClient.sendChatMessage(prompt, summaryProperties.getAiBotName());
        return parseStreamingAnswer(response);
    }

    @Override
    public String analyzeVideoFrames(String frameJson) {
        String prompt = buildVideoPrompt(frameJson);
        String response = difyClient.sendChatMessage(prompt, summaryProperties.getAiBotName());
        return parseStreamingAnswer(response);
    }

    private String buildImagePrompt(String sceneJson, boolean multiScene) {
        String sceneHint = multiScene ? "以下是多场景图片检测数据，请分别分析每个场景" : "以下是单场景图片检测数据";
        return "请根据以下检测数据，图片默认分辨率为800*800，给的信息中位置为绝对位置坐标，分析图片中车辆的聚集位置和类别数量：\n" +
                "1. 位置区域定义：你来确定位置，比如图像中部区域、左侧区域等等。\n" +
                "2. 需输出：\n" +
                "   - 车辆主要聚集在哪些区域？\n" +
                "   - 各类别车辆的数量统计（如car: 10辆, freight car: 2辆等）。\n" +
                sceneHint + "\n" +
                "检测数据：" + sceneJson;
    }

    private String buildVideoPrompt(String frameJson) {
        return "请根据以下视频帧检测数据，分析车辆聚集位置和类别数量：\n" +
                "1. 位置区域定义，你来确定位置，比如图像中部区域、左侧区域等等。\n" +
                "2. 需输出：\n" +
                "   - 每个关键帧的车辆聚集区域。\n" +
                "   - 整个视频中各类别车辆的总数量。\n" +
                "检测数据：" + frameJson;
    }

    private String parseStreamingAnswer(String response) {
        if (response == null || response.isBlank()) {
            return "";
        }
        StringBuilder answer = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new StringReader(response))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.startsWith("data:")) {
                    continue;
                }
                String payload = trimmed.substring(5).trim();
                try {
                    JsonNode node = objectMapper.readTree(payload);
                    if (node.has("answer")) {
                        answer.append(node.get("answer").asText());
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (IOException e) {
            return response;
        }
        return answer.isEmpty() ? response : answer.toString();
    }
}
