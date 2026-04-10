package com.backend.detection.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "检测任务")
@TableName("detect_task")
public class DetectTask {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "任务ID")
    private Integer id;

    @TableField("account_id")
    @Schema(description = "用户ID")
    private Integer accountId;

    @TableField("batch_id")
    @Schema(description = "批次ID")
    private String batchId;

    @TableField("task_name")
    @Schema(description = "任务名称")
    private String taskName;

    @TableField("mode_type")
    @Schema(description = "检测模式")
    private String modeType;

    @TableField("total_count")
    @Schema(description = "总文件数")
    private Integer totalCount;

    @TableField("success_count")
    @Schema(description = "成功数")
    private Integer successCount;

    @TableField("fail_count")
    @Schema(description = "失败数")
    private Integer failCount;

    @TableField("status")
    @Schema(description = "状态")
    private String status;

    @TableField("notify_email")
    @Schema(description = "通知邮箱")
    private String notifyEmail;

    @TableField("result_zip_url")
    @Schema(description = "结果ZIP地址")
    private String resultZipUrl;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField("update_time")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
