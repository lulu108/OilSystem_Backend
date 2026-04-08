package com.backend.detection.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.detection.domain.model.DetectTask;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DetectTaskMapper extends BaseMapper<DetectTask> {
}
