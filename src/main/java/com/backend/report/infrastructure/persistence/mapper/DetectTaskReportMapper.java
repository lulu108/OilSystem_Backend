package com.backend.report.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.report.domain.model.DetectTaskReport;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DetectTaskReportMapper extends BaseMapper<DetectTaskReport> {
}
