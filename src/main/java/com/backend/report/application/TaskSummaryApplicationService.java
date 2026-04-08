package com.backend.report.application;

import org.springframework.stereotype.Service;

@Service
public class TaskSummaryApplicationService {

    private final TaskSummaryGenerator taskSummaryGenerator;

    public TaskSummaryApplicationService(TaskSummaryGenerator taskSummaryGenerator) {
        this.taskSummaryGenerator = taskSummaryGenerator;
    }

    public String generateSummary(Integer taskId) {
        return taskSummaryGenerator.generateSummary(taskId);
    }
}
