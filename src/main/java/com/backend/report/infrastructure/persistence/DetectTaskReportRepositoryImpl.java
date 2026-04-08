package com.backend.report.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.backend.report.domain.model.DetectTaskReport;
import com.backend.report.domain.repository.DetectTaskReportRepository;
import com.backend.report.infrastructure.persistence.mapper.DetectTaskReportMapper;
import org.springframework.stereotype.Repository;

@Repository
public class DetectTaskReportRepositoryImpl implements DetectTaskReportRepository {

    private final DetectTaskReportMapper detectTaskReportMapper;

    public DetectTaskReportRepositoryImpl(DetectTaskReportMapper detectTaskReportMapper) {
        this.detectTaskReportMapper = detectTaskReportMapper;
    }

    @Override
    public DetectTaskReport findByTaskId(Integer taskId) {
        return detectTaskReportMapper.selectOne(new LambdaQueryWrapper<DetectTaskReport>()
                .eq(DetectTaskReport::getTaskId, taskId));
    }

    @Override
    public void save(DetectTaskReport report) {
        detectTaskReportMapper.insert(report);
    }

    @Override
    public void update(DetectTaskReport report) {
        detectTaskReportMapper.updateById(report);
    }
}
