package com.backend.detection.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.backend.detection.config.DetectionProperties;
import com.backend.detection.domain.model.DetectFileRecord;
import com.backend.detection.domain.model.DetectTask;
import com.backend.detection.infrastructure.messaging.DetectionMessagePublisher;
import com.backend.detection.infrastructure.persistence.mapper.DetectFileRecordMapper;
import com.backend.detection.infrastructure.persistence.mapper.DetectTaskMapper;
import com.backend.detection.mq.DetectionMailMessage;
import com.backend.detection.mq.DetectionZipMessage;
import com.backend.storage.infrastructure.minio.MinioService;
import org.springframework.stereotype.Service;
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

@Service
public class DetectionDeliveryApplicationService {

    private final DetectFileRecordMapper detectFileRecordMapper;
    private final DetectTaskMapper detectTaskMapper;
    private final RestTemplate restTemplate;
    private final MinioService minioService;
    private final DetectionMessagePublisher detectionMessagePublisher;
    private final DetectionProperties detectionProperties;

    public DetectionDeliveryApplicationService(DetectFileRecordMapper detectFileRecordMapper,
                                               DetectTaskMapper detectTaskMapper,
                                               RestTemplate restTemplate,
                                               MinioService minioService,
                                               DetectionMessagePublisher detectionMessagePublisher,
                                               DetectionProperties detectionProperties) {
        this.detectFileRecordMapper = detectFileRecordMapper;
        this.detectTaskMapper = detectTaskMapper;
        this.restTemplate = restTemplate;
        this.minioService = minioService;
        this.detectionMessagePublisher = detectionMessagePublisher;
        this.detectionProperties = detectionProperties;
    }

    public void handleZipBuild(DetectionZipMessage message) {
        if (message == null || message.getTaskId() == null) {
            return;
        }
        DetectTask task = detectTaskMapper.selectById(message.getTaskId());
        if (task == null) {
            return;
        }
        List<DetectFileRecord> records = detectFileRecordMapper.selectList(
                new LambdaQueryWrapper<DetectFileRecord>().eq(DetectFileRecord::getTaskId, message.getTaskId())
        );
        if (CollectionUtils.isEmpty(records)) {
            return;
        }

        byte[] zipBytes = buildZip(records);
        if (zipBytes == null || zipBytes.length == 0) {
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
            detectionMessagePublisher.publishMail(mailMessage);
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
        String fileName = "data_" + resolveBaseName(record) + ".json";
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
        } catch (IOException ignored) {
        }
    }

    private byte[] download(String url) {
        try {
            return restTemplate.getForObject(url, byte[].class);
        } catch (Exception ex) {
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
        String path;
        try {
            path = URI.create(url).getPath();
        } catch (Exception ex) {
            path = null;
        }
        if (StringUtils.hasText(path)) {
            int idx = path.lastIndexOf('.');
            if (idx > -1 && idx < path.length() - 1) {
                return path.substring(idx);
            }
        }
        if ("VIDEO".equalsIgnoreCase(mediaType)) {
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
