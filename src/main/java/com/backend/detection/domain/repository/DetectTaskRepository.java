package com.backend.detection.domain.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.backend.detection.domain.model.DetectTask;

public interface DetectTaskRepository {

    void save(DetectTask task);

    DetectTask findById(Integer taskId);

    DetectTask findByBatchId(String batchId);

    void incrementSuccessCount(Integer taskId);

    void incrementFailCount(Integer taskId);

    void updateStatusAndCounts(Integer taskId, String status, int successCount, int failCount);

    void updateResultZipUrl(Integer taskId, String zipUrl);

    IPage<DetectTask> pageByAccountId(Integer accountId, Integer pageNum, Integer pageSize);

    IPage<DetectTask> pageAll(Integer pageNum, Integer pageSize);
}
