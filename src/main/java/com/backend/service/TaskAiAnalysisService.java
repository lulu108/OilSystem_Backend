package com.backend.service;

public interface TaskAiAnalysisService {

    String analyzeImageScenes(String sceneJson, boolean multiScene);

    String analyzeVideoFrames(String frameJson);
}
