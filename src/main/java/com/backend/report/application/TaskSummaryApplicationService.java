package com.backend.report.application;

import org.springframework.stereotype.Service;

@Service
public class TaskSummaryApplicationService {

    private final TaskSummaryService taskSummaryService;

    public TaskSummaryApplicationService(TaskSummaryService taskSummaryService) {
        this.taskSummaryService = taskSummaryService;
    }

    public String generateSummary(Integer taskId) {
        return taskSummaryService.generateSummary(taskId);
    }
}
