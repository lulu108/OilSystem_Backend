package com.backend.service;

import com.backend.entity.DetectFileRecord;
import com.backend.entity.DetectTask;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 检测记录查询服务。
 */
public interface DetectionRecordService {

    /**
     * 根据用户ID查询该用户的所有检测任务。
     */
    List<DetectTask> getTasksByAccountId(Integer accountId);

    /**
     * 根据任务ID查询该任务的所有文件记录。
     */
    List<DetectFileRecord> getRecordsByTaskId(Integer taskId);

    String getSummaryFileByTaskId(Integer taskId);
}
