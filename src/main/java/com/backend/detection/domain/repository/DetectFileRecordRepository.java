package com.backend.detection.domain.repository;

import com.backend.detection.application.dto.DetectionPythonResponseData;
import com.backend.detection.domain.model.DetectFileRecord;

import java.util.List;

public interface DetectFileRecordRepository {

    void save(DetectFileRecord record);

    DetectFileRecord findFirstByTaskId(Integer taskId);

    List<DetectFileRecord> listByTaskIdOrderByCreateTimeAsc(Integer taskId);

    List<DetectFileRecord> listByTaskIdOrderByCreateTimeDesc(Integer taskId);

    void updateSuccess(Long recordId, DetectionPythonResponseData data);

    void updateFailure(Long recordId, String errorMessage);
}
