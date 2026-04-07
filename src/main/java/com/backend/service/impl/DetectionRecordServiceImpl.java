package com.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.backend.entity.DetectFileRecord;
import com.backend.entity.DetectTask;
import com.backend.mapper.DetectFileRecordMapper;
import com.backend.mapper.DetectTaskMapper;
import com.backend.service.DetectionRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
    public IPage<DetectTask> getTasksByAccountId(Integer accountId, Integer pageNum, Integer pageSize) {
        Page<DetectTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DetectTask> queryWrapper = new LambdaQueryWrapper<DetectTask>()
                .eq(DetectTask::getAccountId, accountId)
                .orderByDesc(DetectTask::getCreateTime);
        return detectTaskMapper.selectPage(page, queryWrapper);
    }

    @Override
    public IPage<DetectTask> getAllTasks(Integer pageNum, Integer pageSize) {
        Page<DetectTask> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DetectTask> queryWrapper = new LambdaQueryWrapper<DetectTask>()
                .orderByDesc(DetectTask::getCreateTime);
        return detectTaskMapper.selectPage(page, queryWrapper);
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
