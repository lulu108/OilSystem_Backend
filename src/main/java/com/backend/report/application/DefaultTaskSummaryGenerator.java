package com.backend.report.application;

import com.backend.detection.domain.model.DetectFileRecord;
import com.backend.detection.domain.model.DetectTask;
import com.backend.detection.domain.repository.DetectFileRecordRepository;
import com.backend.detection.domain.repository.DetectTaskRepository;
import com.backend.report.config.TaskSummaryProperties;
import com.backend.report.domain.model.DetectTaskReport;
import com.backend.report.domain.repository.DetectTaskReportRepository;
import com.backend.report.infrastructure.gateway.TaskAiAnalysisService;
import com.backend.report.infrastructure.media.FileDownloadUtil;
import com.backend.report.infrastructure.media.VideoFrameExtractor;
import com.backend.report.infrastructure.renderer.TaskPdfGenerator;
import com.backend.storage.infrastructure.minio.MinioService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DefaultTaskSummaryGenerator implements TaskSummaryGenerator {

    private static final String STATUS_GENERATING = "GENERATING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";
    private static final String MODE_FUSION = "FUSION";
    private static final String MODE_IR = "IR";
    private static final String DETECTIONS_SUFFIX = "_detections";
    private static final String EXT_PNG = ".png";

    private final DetectTaskRepository detectTaskRepository;
    private final DetectFileRecordRepository detectFileRecordRepository;
    private final DetectTaskReportRepository detectTaskReportRepository;
    private final TaskAiAnalysisService taskAiAnalysisService;
    private final TaskPdfGenerator taskPdfGenerator;
    private final MinioService minioService;
    private final TaskSummaryProperties summaryProperties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String generateSummary(Integer taskId) {
        DetectTask task = detectTaskRepository.findById(taskId);
        if (task == null) {
            throw new RuntimeException("检测任务不存在");
        }
        List<DetectFileRecord> records = detectFileRecordRepository.listByTaskIdOrderByCreateTimeAsc(taskId);
        if (records.isEmpty()) {
            throw new RuntimeException("检测文件记录为空");
        }

        DetectTaskReport report = detectTaskReportRepository.findByTaskId(taskId);
        if (report != null && STATUS_SUCCESS.equals(report.getStatus()) && report.getPdfUrl() != null) {
            try {
                return report.getPdfUrl();
            } catch (RuntimeException ignored) {
                System.out.println("已存在PDF下载失败，重新生成: " + ignored.getMessage());
            }
        }

        boolean isNew = report == null;
        if (isNew) {
            report = new DetectTaskReport();
            report.setTaskId(taskId);
        }
        report.setStatus(STATUS_GENERATING);
        report.setErrorMsg(null);
        if (isNew) {
            detectTaskReportRepository.save(report);
        } else {
            detectTaskReportRepository.update(report);
        }

        try {
            SummaryContent summaryContent = buildSummaryContent(task, records);
            byte[] pdfBytes = taskPdfGenerator.generatePdf(summaryContent.getMarkdown());
            String pdfName = "task-summary-" + taskId + ".pdf";
            String pdfUrl = minioService.uploadImage(pdfName, pdfBytes, "application/pdf");
            System.out.println("PDF上传成功，URL: " + pdfUrl);
            DetectTaskReport update = new DetectTaskReport();
            update.setId(report.getId());
            update.setPdfName(pdfName);
            update.setPdfUrl(pdfUrl);
            update.setStatus(STATUS_SUCCESS);
            update.setErrorMsg(null);
            detectTaskReportRepository.update(update);
            return pdfUrl;
        } catch (RuntimeException ex) {
            DetectTaskReport update = new DetectTaskReport();
            System.out.println("生成总结失败: " + ex.getMessage());
            update.setId(report.getId());
            update.setStatus(STATUS_FAILED);
            update.setErrorMsg(ex.getMessage());
            detectTaskReportRepository.update(update);
            throw ex;
        }
    }

    private SummaryContent buildSummaryContent(DetectTask task, List<DetectFileRecord> records) {
        String mediaType = records.get(0).getMediaType();
        System.out.println("检测到媒体类型: " + mediaType);
        if (isVideo(mediaType)) {
            if (records.size() > 1) {
                throw new RuntimeException("视频任务仅支持单文件总结");
            }
            System.out.println("检测到视频媒体类型，构建视频总结");
            return buildVideoSummary(task, records.get(0));
        }
        return buildImageSummary(task, records);
    }

    private SummaryContent buildImageSummary(DetectTask task, List<DetectFileRecord> records) {
        StringBuilder markdown = new StringBuilder();
        markdown.append("# 检测任务总结报告\n\n");
        appendTaskHeader(markdown, task);

        ArrayNode sceneArray = objectMapper.createArrayNode();
        int index = 1;
        for (DetectFileRecord record : records) {
            String sceneName = resolveSceneName(record, index++);
            markdown.append("## ").append(sceneName).append("\n\n");
            appendImageSection(markdown, task, record);

            String jsonText = FileDownloadUtil.downloadAsString(record.getJsonResultUrl());
            ArrayNode detections = parseImageDetections(jsonText);
            ObjectNode sceneNode = objectMapper.createObjectNode();
            sceneNode.put("scene", sceneName);
            sceneNode.set("detections", detections);
            sceneArray.add(sceneNode);
        }

        boolean multiScene = records.size() > 1;
        String aiInput = sceneArray.toString();
        String analysis = taskAiAnalysisService.analyzeImageScenes(aiInput, multiScene);
        markdown.append("## AI分析结论\n\n");
        markdown.append(analysis).append("\n");

        return new SummaryContent(markdown.toString());
    }

    private SummaryContent buildVideoSummary(DetectTask task, DetectFileRecord record) {
        StringBuilder markdown = new StringBuilder();
        markdown.append("# 检测任务总结报告\n\n");
        appendTaskHeader(markdown, task);

        String videoUrl = resolveVideoUrl(task, record);
        byte[] videoBytes = FileDownloadUtil.downloadAsBytes(videoUrl);
        List<VideoFrameExtractor.FrameInfo> frames = VideoFrameExtractor.extractFrames(
                videoBytes, summaryProperties.getVideoFrameIntervalSeconds());

        List<Integer> targetSeconds = frames.stream()
                .map(VideoFrameExtractor.FrameInfo::getSecond)
                .toList();
        int interval = summaryProperties.getVideoFrameIntervalSeconds();

        markdown.append("## 关键帧\n\n");
        for (VideoFrameExtractor.FrameInfo frame : frames) {
            markdown.append("### 帧 ").append(frame.getFrameId())
                    .append("（").append(frame.getSecond()).append("s）\n\n");
            markdown.append(buildImageTag("frame-" + frame.getFrameId(), frame.getImageBytes(), "image/jpeg"))
                    .append("\n\n");
        }
        System.out.println("提取关键帧完成，开始AI分析，提取帧数：" + frames.size());

        String jsonText = FileDownloadUtil.downloadAsString(record.getJsonResultUrl());
        System.out.println("下载视频检测JSON完成，长度: " + jsonText.length());

        String aiInput = buildVideoDetectionJson(jsonText, targetSeconds, interval);

        System.out.println("AI输入数据（与视频帧严格对应）：" + aiInput);
        String analysis = taskAiAnalysisService.analyzeVideoFrames(aiInput);
        markdown.append("## AI分析结论\n\n");
        markdown.append(analysis).append("\n");

        return new SummaryContent(markdown.toString());
    }

    private void appendTaskHeader(StringBuilder markdown, DetectTask task) {
        String createTime = task.getCreateTime() == null ? "" : task.getCreateTime()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.CHINA));
        markdown.append("- 任务ID：").append(task.getId()).append("\n");
        markdown.append("- 任务名称：").append(valueOrDefault(task.getTaskName(), "未命名"))
                .append("\n");
        markdown.append("- 检测模式：").append(task.getModeType()).append("\n");
        markdown.append("- 创建时间：").append(createTime).append("\n\n");
    }

    private void appendImageSection(StringBuilder markdown, DetectTask task, DetectFileRecord record) {
        String mode = task.getModeType();
        if (MODE_FUSION.equalsIgnoreCase(mode)) {
            markdown.append(buildImageBlock("RGB原图", record.getOriginalRgbUrl()));
            markdown.append(buildImageBlock("IR原图", record.getOriginalIrUrl()));
            markdown.append(buildImageBlock("融合结果图", record.getResultFusionUrl()));
        } else if (MODE_IR.equalsIgnoreCase(mode)) {
            markdown.append(buildImageBlock("IR原图", record.getOriginalIrUrl()));
            markdown.append(buildImageBlock("IR结果图", record.getResultIrUrl()));
        } else {
            markdown.append(buildImageBlock("RGB原图", record.getOriginalRgbUrl()));
            markdown.append(buildImageBlock("RGB结果图", record.getResultRgbUrl()));
        }
    }

    private String buildImageBlock(String title, String url) {
        if (url == null || url.isBlank()) {
            return "";
        }
        byte[] bytes = FileDownloadUtil.downloadAsBytes(url);
        String contentType = resolveImageContentType(url);
        return "**" + title + "**\n\n" + buildImageTag(title, bytes, contentType) + "\n\n";
    }

    private String buildImageTag(String alt, byte[] bytes, String contentType) {
        String base64 = Base64.getEncoder().encodeToString(bytes);
        return "<img alt='" + alt + "' src='data:" + contentType + ";base64," + base64 + "' />";
    }

    private ArrayNode parseImageDetections(String jsonText) {
        ArrayNode detections = objectMapper.createArrayNode();
        try {
            JsonNode root = objectMapper.readTree(jsonText);
            root.fieldNames().forEachRemaining(fieldName -> {
                JsonNode fieldValue = root.get(fieldName);
                if (fieldName.endsWith(DETECTIONS_SUFFIX) && fieldValue != null && fieldValue.isArray()) {
                    fieldValue.forEach(node -> detections.add(simplifyDetection(node)));
                }
            });
        } catch (Exception e) {
            throw new RuntimeException("解析图片JSON失败", e);
        }
        return detections;
    }

    private String buildVideoDetectionJson(String jsonText, List<Integer> targetSeconds, int interval) {
        ArrayNode frames = objectMapper.createArrayNode();
        try {
            JsonNode root = objectMapper.readTree(jsonText);
            String[] detectionKeys = {"fusion_detections", "rgb_detections", "ir_detections"};

            for (String key : detectionKeys) {
                JsonNode detectionArray = root.path(key);
                if (detectionArray.isArray() && !detectionArray.isEmpty()) {
                    for (JsonNode frameNode : detectionArray) {
                        int jsonFrameId = frameNode.path("frameId").asInt();
                        int frameSecond = (jsonFrameId - 1) * interval;

                        if (!targetSeconds.contains(frameSecond)) {
                            continue;
                        }

                        ObjectNode frame = objectMapper.createObjectNode();
                        frame.put("frameId", jsonFrameId);
                        frame.put("second", frameSecond);

                        ArrayNode objects = objectMapper.createArrayNode();
                        JsonNode objectNodes = frameNode.path("objects");
                        if (objectNodes.isArray() && !objectNodes.isEmpty()) {
                            for (JsonNode obj : objectNodes) {
                                objects.add(simplifyDetection(obj));
                            }
                        }
                        frame.set("objects", objects);
                        frames.add(frame);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("解析视频JSON失败（已按秒对齐视频帧）", e);
        }

        System.out.println("解析完成，匹配视频帧数量：" + frames.size());
        return frames.toString();
    }

    private ObjectNode simplifyDetection(JsonNode node) {
        ObjectNode result = objectMapper.createObjectNode();
        result.put("className", node.path("className").asText(""));
        copyIfPresent(node, result, "x1");
        copyIfPresent(node, result, "y1");
        copyIfPresent(node, result, "x2");
        copyIfPresent(node, result, "y2");
        copyIfPresent(node, result, "x3");
        copyIfPresent(node, result, "y3");
        copyIfPresent(node, result, "x4");
        copyIfPresent(node, result, "y4");
        return result;
    }

    private void copyIfPresent(JsonNode source, ObjectNode target, String field) {
        JsonNode value = source.get(field);
        if (value != null && value.isNumber()) {
            target.put(field, value.asDouble());
        }
    }

    private String resolveSceneName(DetectFileRecord record, int index) {
        if (record.getFileName() != null && !record.getFileName().isBlank()) {
            return "场景 " + index + "（" + record.getFileName() + "）";
        }
        return "场景 " + index;
    }

    private String resolveVideoUrl(DetectTask task, DetectFileRecord record) {
        String mode = task.getModeType();
        String url;
        if (MODE_FUSION.equalsIgnoreCase(mode)) {
            url = record.getResultFusionUrl();
        } else if (MODE_IR.equalsIgnoreCase(mode)) {
            url = record.getResultIrUrl();
        } else {
            url = record.getResultRgbUrl();
        }
        if (url == null || url.isBlank()) {
            if (MODE_IR.equalsIgnoreCase(mode)) {
                url = record.getOriginalIrUrl();
            } else {
                url = record.getOriginalRgbUrl();
            }
        }
        if (url == null || url.isBlank()) {
            throw new RuntimeException("视频URL为空");
        }
        return url;
    }

    private boolean isVideo(String mediaType) {
        return mediaType != null && mediaType.toUpperCase(Locale.ROOT).contains("VIDEO");
    }

    private String resolveImageContentType(String url) {
        String lower = url == null ? "" : url.toLowerCase(Locale.ROOT);
        if (lower.endsWith(EXT_PNG)) {
            return "image/png";
        }
        return "image/jpeg";
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private static class SummaryContent {
        private final String markdown;

        private SummaryContent(String markdown) {
            this.markdown = markdown;
        }

        public String getMarkdown() {
            return markdown;
        }
    }
}
