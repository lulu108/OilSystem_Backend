package com.backend.report.infrastructure.gateway;

public interface TaskAiAnalysisService {

    String analyzeImageScenes(String sceneJson, boolean multiScene);

    String analyzeVideoFrames(String frameJson);
}
