package com.backend.detection.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.backend.detection.application.dto.DetectionPythonResponseData;
import com.backend.detection.domain.model.DetectFileRecord;
import com.backend.detection.domain.repository.DetectFileRecordRepository;
import com.backend.detection.infrastructure.persistence.mapper.DetectFileRecordMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DetectFileRecordRepositoryImpl implements DetectFileRecordRepository {

    private final DetectFileRecordMapper detectFileRecordMapper;

    public DetectFileRecordRepositoryImpl(DetectFileRecordMapper detectFileRecordMapper) {
        this.detectFileRecordMapper = detectFileRecordMapper;
    }

    @Override
    public void save(DetectFileRecord record) {
        detectFileRecordMapper.insert(record);
    }

    @Override
    public DetectFileRecord findFirstByTaskId(Integer taskId) {
        return detectFileRecordMapper.selectOne(new LambdaQueryWrapper<DetectFileRecord>()
                .eq(DetectFileRecord::getTaskId, taskId)
                .last("limit 1"));
    }

    @Override
    public List<DetectFileRecord> listByTaskIdOrderByCreateTimeAsc(Integer taskId) {
        return detectFileRecordMapper.selectList(new LambdaQueryWrapper<DetectFileRecord>()
                .eq(DetectFileRecord::getTaskId, taskId)
                .orderByAsc(DetectFileRecord::getCreateTime));
    }

    @Override
    public List<DetectFileRecord> listByTaskIdOrderByCreateTimeDesc(Integer taskId) {
        return detectFileRecordMapper.selectList(new LambdaQueryWrapper<DetectFileRecord>()
                .eq(DetectFileRecord::getTaskId, taskId)
                .orderByDesc(DetectFileRecord::getCreateTime));
    }

    @Override
    public void updateSuccess(Long recordId, DetectionPythonResponseData data) {
        LambdaUpdateWrapper<DetectFileRecord> update = new LambdaUpdateWrapper<>();
        update.eq(DetectFileRecord::getId, recordId)
                .set(DetectFileRecord::getStatus, "SUCCESS")
                .set(DetectFileRecord::getResultRgbUrl, data.getResultRgbUrl())
                .set(DetectFileRecord::getResultIrUrl, data.getResultIrUrl())
                .set(DetectFileRecord::getResultFusionUrl, data.getResultFusionUrl())
                .set(DetectFileRecord::getJsonResultUrl, data.getJsonResultUrl())
                .set(DetectFileRecord::getDetectCount, data.getDetectCount())
                .set(DetectFileRecord::getErrorMsg, null);
        detectFileRecordMapper.update(null, update);
    }

    @Override
    public void updateFailure(Long recordId, String errorMessage) {
        LambdaUpdateWrapper<DetectFileRecord> update = new LambdaUpdateWrapper<>();
        update.eq(DetectFileRecord::getId, recordId)
                .set(DetectFileRecord::getStatus, "FAILED")
                .set(DetectFileRecord::getErrorMsg, errorMessage);
        detectFileRecordMapper.update(null, update);
    }
}
