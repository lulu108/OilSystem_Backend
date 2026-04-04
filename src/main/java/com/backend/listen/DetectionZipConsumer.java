package com.backend.listen;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.backend.config.DetectionProperties;
import com.backend.entity.DetectFileRecord;
import com.backend.entity.DetectTask;
import com.backend.mapper.DetectFileRecordMapper;
import com.backend.mapper.DetectTaskMapper;
import com.backend.mq.DetectionMailMessage;
import com.backend.mq.DetectionZipMessage;
import com.backend.service.MinioService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Component
@RabbitListener(queues = "detection.zip.queue")
public class DetectionZipConsumer {

    @Resource
    private DetectFileRecordMapper detectFileRecordMapper;

    @Resource
    private DetectTaskMapper detectTaskMapper;

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private MinioService minioService;

    @Resource
    private AmqpTemplate amqpTemplate;

    @Resource
    private DetectionProperties detectionProperties;

    @RabbitHandler
    public void handleMessage(String payload) {
        DetectionZipMessage message = JSON.parseObject(payload, DetectionZipMessage.class);
        if (message == null || message.getTaskId() == null) {
            log.warn("Detection zip message is invalid: {}", payload);
            return;
        }

        DetectTask task = detectTaskMapper.selectById(message.getTaskId());
        if (task == null) {
            return;
        }

        List<DetectFileRecord> records = detectFileRecordMapper.selectList(
                new LambdaQueryWrapper<DetectFileRecord>().eq(DetectFileRecord::getTaskId, message.getTaskId()));
        if (CollectionUtils.isEmpty(records)) {
            return;
        }

        byte[] zipBytes = buildZip(records);
        if (zipBytes == null || zipBytes.length == 0) {
            log.warn("Detection zip is empty for task {}", message.getTaskId());
            return;
        }

        String zipObjectName = buildZipObjectName(task);
        String zipUrl = minioService.uploadImage(zipObjectName, zipBytes, "application/zip");

        LambdaUpdateWrapper<DetectTask> update = new LambdaUpdateWrapper<>();
        update.eq(DetectTask::getId, task.getId())
                .set(DetectTask::getResultZipUrl, zipUrl);
        detectTaskMapper.update(null, update);

        if (StringUtils.hasText(message.getNotifyEmail())) {
            DetectionMailMessage mailMessage = new DetectionMailMessage();
            mailMessage.setEmail(message.getNotifyEmail());
            mailMessage.setResultZipUrl(zipUrl);
            mailMessage.setTaskName(task.getTaskName());
            mailMessage.setBatchId(task.getBatchId());
            amqpTemplate.convertAndSend("detection.direct", "detection.mail", JSON.toJSONString(mailMessage));
        }
    }

    private byte[] buildZip(List<DetectFileRecord> records) {
        Set<String> usedNames = new HashSet<>();
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             ZipOutputStream zipStream = new ZipOutputStream(outputStream)) {
            for (DetectFileRecord record : records) {
                addResultEntry(record, zipStream, usedNames);
                addJsonEntry(record, zipStream, usedNames);
            }
            zipStream.finish();
            return outputStream.toByteArray();
        } catch (IOException ex) {
            log.error("Failed to build zip", ex);
            return null;
        }
    }

    private void addResultEntry(DetectFileRecord record, ZipOutputStream zipStream, Set<String> usedNames) {
        String resultUrl = resolveResultUrl(record);
        if (!StringUtils.hasText(resultUrl)) {
            return;
        }
        byte[] data = download(resultUrl);
        if (data == null || data.length == 0) {
            return;
        }
        String fileName = buildResultFileName(record, resultUrl);
        writeEntry(zipStream, usedNames, fileName, data);
    }

    private void addJsonEntry(DetectFileRecord record, ZipOutputStream zipStream, Set<String> usedNames) {
        if (!StringUtils.hasText(record.getJsonResultUrl())) {
            return;
        }
        byte[] data = download(record.getJsonResultUrl());
        if (data == null || data.length == 0) {
            return;
        }
        String baseName = resolveBaseName(record);
        String fileName = "data_" + baseName + ".json";
        writeEntry(zipStream, usedNames, fileName, data);
    }

    private void writeEntry(ZipOutputStream zipStream, Set<String> usedNames, String name, byte[] data) {
        if (!StringUtils.hasText(name)) {
            return;
        }
        String entryName = ensureUniqueName(name, usedNames);
        try {
            zipStream.putNextEntry(new ZipEntry(entryName));
            zipStream.write(data);
            zipStream.closeEntry();
        } catch (IOException ex) {
            log.error("Failed to write zip entry {}", entryName, ex);
        }
    }

    private byte[] download(String url) {
        try {
            return restTemplate.getForObject(url, byte[].class);
        } catch (Exception ex) {
            log.error("Failed to download {}", url, ex);
            return null;
        }
    }

    private String resolveResultUrl(DetectFileRecord record) {
        if (StringUtils.hasText(record.getResultFusionUrl())) {
            return record.getResultFusionUrl();
        }
        if (StringUtils.hasText(record.getResultRgbUrl())) {
            return record.getResultRgbUrl();
        }
        return record.getResultIrUrl();
    }

    private String buildResultFileName(DetectFileRecord record, String resultUrl) {
        if (StringUtils.hasText(record.getFileName())) {
            return "result_" + record.getFileName();
        }
        String extension = resolveExtension(resultUrl, record.getMediaType());
        return "result_" + resolveBaseName(record) + extension;
    }

    private String resolveBaseName(DetectFileRecord record) {
        if (StringUtils.hasText(record.getFileName())) {
            String name = record.getFileName();
            int idx = name.lastIndexOf('.');
            return idx > 0 ? name.substring(0, idx) : name;
        }
        return "record_" + record.getId();
    }

    private String resolveExtension(String url, String mediaType) {
        String path = null;
        try {
            path = URI.create(url).getPath();
        } catch (Exception ignored) {
            path = null;
        }
        if (StringUtils.hasText(path)) {
            int idx = path.lastIndexOf('.');
            if (idx > -1 && idx < path.length() - 1) {
                return path.substring(idx);
            }
        }
        if (mediaType != null && mediaType.equalsIgnoreCase("VIDEO")) {
            return ".mp4";
        }
        return ".jpg";
    }

    private String ensureUniqueName(String name, Set<String> usedNames) {
        if (usedNames.add(name)) {
            return name;
        }
        int index = 1;
        String candidate = name;
        while (!usedNames.add(candidate)) {
            candidate = name.replaceFirst("(\\.[^.]*)$", "_" + index + "$1");
            if (candidate.equals(name)) {
                candidate = name + "_" + index;
            }
            index++;
        }
        return candidate;
    }

    private String buildZipObjectName(DetectTask task) {
        String prefix = detectionProperties.getZipPrefix();
        if (!StringUtils.hasText(prefix)) {
            prefix = "detect-zip";
        }
        String batchId = StringUtils.hasText(task.getBatchId()) ? task.getBatchId() : String.valueOf(task.getId());
        return prefix + "/" + batchId + ".zip";
    }
}
