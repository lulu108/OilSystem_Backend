package com.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.entity.DetectFileRecord;
import com.backend.entity.DetectTask;
import com.backend.mapper.DetectFileRecordMapper;
import com.backend.mapper.DetectTaskMapper;
import com.backend.service.DetectionRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 检测记录查询实现。
 * @author tyuou2
 */
@Service
@RequiredArgsConstructor
public class DetectionRecordServiceImpl implements DetectionRecordService {

    private final DetectTaskMapper detectTaskMapper;
    private final DetectFileRecordMapper detectFileRecordMapper;
    private final com.backend.service.TaskSummaryService taskSummaryService;

    @Override
    public List<DetectTask> getTasksByAccountId(Integer accountId) {
        return detectTaskMapper.selectList(new LambdaQueryWrapper<DetectTask>()
                .eq(DetectTask::getAccountId, accountId)
                .orderByDesc(DetectTask::getCreateTime));
    }

    @Override
    public List<DetectFileRecord> getRecordsByTaskId(Integer taskId) {
        return detectFileRecordMapper.selectList(new LambdaQueryWrapper<DetectFileRecord>()
                .eq(DetectFileRecord::getTaskId, taskId)
                .orderByDesc(DetectFileRecord::getCreateTime));
    }

    @Override
    public String getSummaryFileByTaskId(Integer taskId) {
        return taskSummaryService.generateSummary(taskId);
    }
}
