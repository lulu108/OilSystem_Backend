package com.backend.ai.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.backend.ai.domain.model.ChatHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI问答历史记录Mapper接口
 *
 * 继承MyBatis-Plus的BaseMapper，提供AI历史记录的基础CRUD操作。
 * 无需手动编写SQL，通过MyBatis-Plus自动生成。
 * 支持复杂的条件查询和分页，便于实现历史记录的检索。
 * 集成Spring环境，自动注入到Service层进行业务操作。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Mapper
public interface ChatHistoryMapper extends BaseMapper<ChatHistory> {
}

