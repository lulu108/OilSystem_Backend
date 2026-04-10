package com.backend.detection.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.backend.detection.domain.model.DetectTask;
import com.backend.detection.domain.repository.DetectTaskRepository;
import com.backend.detection.infrastructure.persistence.mapper.DetectTaskMapper;
import org.springframework.stereotype.Repository;

@Repository
public class DetectTaskRepositoryImpl implements DetectTaskRepository {

    private final DetectTaskMapper detectTaskMapper;

    public DetectTaskRepositoryImpl(DetectTaskMapper detectTaskMapper) {
        this.detectTaskMapper = detectTaskMapper;
    }

    @Override
    public void save(DetectTask task) {
        detectTaskMapper.insert(task);
    }

    @Override
    public DetectTask findById(Integer taskId) {
        return detectTaskMapper.selectById(taskId);
    }

    @Override
    public DetectTask findByBatchId(String batchId) {
        return detectTaskMapper.selectOne(new LambdaQueryWrapper<DetectTask>()
                .eq(DetectTask::getBatchId, batchId));
    }

    @Override
    public void incrementSuccessCount(Integer taskId) {
        LambdaUpdateWrapper<DetectTask> update = new LambdaUpdateWrapper<>();
        update.eq(DetectTask::getId, taskId)
                .setSql("success_count = success_count + 1");
        detectTaskMapper.update(null, update);
    }

    @Override
    public void incrementFailCount(Integer taskId) {
        LambdaUpdateWrapper<DetectTask> update = new LambdaUpdateWrapper<>();
        update.eq(DetectTask::getId, taskId)
                .setSql("fail_count = fail_count + 1");
        detectTaskMapper.update(null, update);
    }

    @Override
    public void updateStatusAndCounts(Integer taskId, String status, int successCount, int failCount) {
        LambdaUpdateWrapper<DetectTask> update = new LambdaUpdateWrapper<>();
        update.eq(DetectTask::getId, taskId)
                .set(DetectTask::getStatus, status)
                .set(DetectTask::getSuccessCount, successCount)
                .set(DetectTask::getFailCount, failCount);
        detectTaskMapper.update(null, update);
    }

    @Override
    public void updateResultZipUrl(Integer taskId, String zipUrl) {
        LambdaUpdateWrapper<DetectTask> update = new LambdaUpdateWrapper<>();
        update.eq(DetectTask::getId, taskId)
                .set(DetectTask::getResultZipUrl, zipUrl);
        detectTaskMapper.update(null, update);
    }

    @Override
    public IPage<DetectTask> pageByAccountId(Integer accountId, Integer pageNum, Integer pageSize) {
        Page<DetectTask> page = new Page<>(pageNum, pageSize);
        return detectTaskMapper.selectPage(page, new LambdaQueryWrapper<DetectTask>()
                .eq(DetectTask::getAccountId, accountId)
                .orderByDesc(DetectTask::getCreateTime));
    }

    @Override
    public IPage<DetectTask> pageAll(Integer pageNum, Integer pageSize) {
        Page<DetectTask> page = new Page<>(pageNum, pageSize);
        return detectTaskMapper.selectPage(page, new LambdaQueryWrapper<DetectTask>()
                .orderByDesc(DetectTask::getCreateTime));
    }
}
