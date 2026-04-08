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
@Schema(name = "检测文件记录")
@TableName("detect_file_record")
public class DetectFileRecord {

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "记录ID")
    private Long id;

    @TableField("task_id")
    @Schema(description = "任务ID")
    private Integer taskId;

    @TableField("file_name")
    @Schema(description = "原始文件名")
    private String fileName;

    @TableField("media_type")
    @Schema(description = "媒体类型")
    private String mediaType;

    @TableField("original_rgb_url")
    @Schema(description = "原始RGB地址")
    private String originalRgbUrl;

    @TableField("original_ir_url")
    @Schema(description = "原始IR地址")
    private String originalIrUrl;

    @TableField("result_rgb_url")
    @Schema(description = "结果RGB地址")
    private String resultRgbUrl;

    @TableField("result_ir_url")
    @Schema(description = "结果IR地址")
    private String resultIrUrl;

    @TableField("result_fusion_url")
    @Schema(description = "融合结果地址")
    private String resultFusionUrl;

    @TableField("json_result_url")
    @Schema(description = "JSON结果地址")
    private String jsonResultUrl;

    @TableField("detect_count")
    @Schema(description = "检测数量")
    private Integer detectCount;

    @TableField("status")
    @Schema(description = "状态")
    private String status;

    @TableField("error_msg")
    @Schema(description = "错误信息")
    private String errorMsg;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
