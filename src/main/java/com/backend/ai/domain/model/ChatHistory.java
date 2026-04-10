package com.backend.ai.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI问答历史记录实体类
 *
 * 用于存储用户与AI机器人之间的对话记录。
 * 记录包含用户信息、关联的机器人名称、用户的提问内容、AI的回答内容以及可选的图片附件。
 * 集成MyBatis-Plus实现高效的数据持久化，提供完整的数据访问能力。
 * 包含对话的时间戳，支持历史记录的按时间排序和检索。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "AI问答历史记录")
@TableName("chat_history")
public class ChatHistory {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "历史记录ID")
    private Long id;

    @Schema(description = "关联的用户ID")
    private Integer accountId;

    @Schema(description = "使用的Bot名称")
    private String botName;

    @Schema(description = "用户的提问内容")
    private String query;

    @Schema(description = "AI的回答内容")
    private String response;

    @Schema(description = "图片URL（如有）")
    private String imageUrl;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}

