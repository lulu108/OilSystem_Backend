package com.ddt_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ddt_backend.entity.Account;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-13
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {
}
