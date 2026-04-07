package com.backend.service;

import com.backend.entity.DetectFileRecord;
import com.backend.entity.DetectTask;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 检测记录查询服务。
 * @author tyuou2
 */
public interface DetectionRecordService {

    /**
     * 根据用户ID查询该用户的所有检测任务。
     * @param accountId 用户ID
     * @return 检测任务列表
     */
    List<DetectTask> getTasksByAccountId(Integer accountId);

    /**
     * 根据用户ID分页查询检测任务。
     * @param accountId 用户ID
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页大小
     * @return 分页后的检测任务
     */
    IPage<DetectTask> getTasksByAccountId(Integer accountId, Integer pageNum, Integer pageSize);

    IPage<DetectTask> getAllTasks(Integer pageNum, Integer pageSize);
    /**
     * 根据任务ID查询该任务的所有文件记录。
     * @param taskId 任务ID
     * @return 文件记录列表
     */
    List<DetectFileRecord> getRecordsByTaskId(Integer taskId);

    /**
     * 生成并获取任务总结文件的访问地址。
     * @param taskId 任务ID
     * @return 任务总结文件地址
     */
    String getSummaryFileByTaskId(Integer taskId);
}
