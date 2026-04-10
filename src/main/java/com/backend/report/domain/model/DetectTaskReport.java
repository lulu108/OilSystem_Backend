package com.backend.report.domain.model;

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
@Schema(name = "检测任务PDF总结报告")
@TableName("detect_task_report")
public class DetectTaskReport {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "报告ID")
    private Long id;

    @TableField("task_id")
    @Schema(description = "检测任务ID")
    private Integer taskId;

    @TableField("pdf_url")
    @Schema(description = "PDF报告地址")
    private String pdfUrl;

    @TableField("pdf_name")
    @Schema(description = "PDF报告文件名")
    private String pdfName;

    @TableField("status")
    @Schema(description = "生成状态")
    private String status;

    @TableField("error_msg")
    @Schema(description = "错误信息")
    private String errorMsg;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField("update_time")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
