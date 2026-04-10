package com.backend.report.domain.repository;

import com.backend.report.domain.model.DetectTaskReport;

public interface DetectTaskReportRepository {

    DetectTaskReport findByTaskId(Integer taskId);

    void save(DetectTaskReport report);

    void update(DetectTaskReport report);
}
