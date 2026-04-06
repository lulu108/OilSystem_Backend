# 检测任务总结PDF生成功能开发需求

## 一、任务目标

基于现有的检测任务数据，实现**检测任务总结PDF的生成与存储**功能。该功能需支持单场景图片、多场景图片、单场景视频三种类型的检测数据处理，并通过AI分析生成包含图片/视频帧、检测结果、AI分析结论的PDF报告。

---

## 二、上下文与现有代码

### 1. 数据库表结构

请参考以下表结构（已存在，无需修改）：
```
/*
 Navicat Premium Dump SQL

 Source Server         : server
 Source Server Type    : MySQL
 Source Server Version : 80044 (8.0.44)
 Source Host           : 113.47.144.200:33060
 Source Schema         : ddt

 Target Server Type    : MySQL
 Target Server Version : 80044 (8.0.44)
 File Encoding         : 65001

 Date: 06/04/2026 15:54:31
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for account
-- ----------------------------
DROP TABLE IF EXISTS `account`;
CREATE TABLE `account`  (
  `account_id` mediumint UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `role` tinyint NOT NULL COMMENT '用户角色',
  `account_number` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '账号',
  `password` varchar(70) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `email` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '邮箱',
  `picture` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  PRIMARY KEY (`account_id`) USING BTREE,
  UNIQUE INDEX `UK_Email`(`email` ASC) USING BTREE,
  UNIQUE INDEX `UK_AccountNumber`(`account_number` ASC) USING BTREE,
  INDEX `IDX_Role`(`role` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22707 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for chat_history
-- ----------------------------
DROP TABLE IF EXISTS `chat_history`;
CREATE TABLE `chat_history`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `account_id` int NULL DEFAULT NULL COMMENT '用户ID',
  `bot_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '机器人名称',
  `query` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '提问内容',
  `response` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '回答内容',
  `image_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片URL',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI问答历史记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for detect_file_record
-- ----------------------------
DROP TABLE IF EXISTS `detect_file_record`;
CREATE TABLE `detect_file_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` int NOT NULL COMMENT '关联detect_task.id',
  `media_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '媒体类型：IMAGE, VIDEO',
  `original_rgb_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '可见光原图/视频地址',
  `original_ir_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '红外原图/视频地址',
  `result_rgb_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '可见光结果渲染图/视频',
  `result_ir_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '红外结果渲染图/视频',
  `result_fusion_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '融合结果渲染图/视频（双模态模式下主要用这个）',
  `json_result_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '检测详细JSON数据地址',
  `detect_count` int NULL DEFAULT 0 COMMENT '检测到的目标数量',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'PROCESSING' COMMENT '状态：PROCESSING, SUCCESS, FAILED',
  `error_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '错误信息',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '时间',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_task_id`(`task_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 52 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '检测文件明细表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for detect_task
-- ----------------------------
DROP TABLE IF EXISTS `detect_task`;
CREATE TABLE `detect_task`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `account_id` int NOT NULL COMMENT '用户ID',
  `batch_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '批次号/任务ID（UUID）',
  `task_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '任务名称（如：20260404航拍数据）',
  `mode_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '检测模式：RGB(单可见光), IR(单红外), FUSION(双模态融合)',
  `total_count` int NULL DEFAULT 0 COMMENT '文件总数',
  `success_count` int NULL DEFAULT 0 COMMENT '成功数量',
  `fail_count` int NULL DEFAULT 0 COMMENT '失败数量',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING(处理中), COMPLETED(完成), PARTIAL(部分完成), FAILED(失败)',
  `notify_email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '通知邮箱',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `result_zip_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `batch_id`(`batch_id` ASC) USING BTREE,
  INDEX `idx_batch_id`(`batch_id` ASC) USING BTREE,
  INDEX `idx_account_id`(`account_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 44 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '检测任务主表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for detect_task_report
-- ----------------------------
DROP TABLE IF EXISTS `detect_task_report`;
CREATE TABLE `detect_task_report`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` int NOT NULL COMMENT '关联detect_task.id 检测任务ID',
  `pdf_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'PDF报告云端存储URL地址',
  `pdf_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT 'PDF报告文件名',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'GENERATING' COMMENT '生成状态：GENERATING(生成中), SUCCESS(生成成功), FAILED(生成失败)',
  `error_msg` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '生成失败错误信息',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'PDF创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'PDF更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_task_id`(`task_id` ASC) USING BTREE COMMENT '一个任务只能对应一份PDF报告',
  INDEX `idx_task_id`(`task_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '检测任务PDF总结报告表' ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;

```
- `detect_task`：检测任务主表（包含任务ID、模式类型、文件总数等）

- `detect_file_record`：检测文件明细表（包含原始图/视频URL、结果图/视频URL、JSON结果URL、媒体类型等）

- `detect_task_report`：检测任务PDF报告表（需用于存储生成的PDF URL）

### 2. 现有代码入口

- **Controller层**：`DetectionRecordController.java`

    ```Java
    
    @GetMapping("/tasks/summary")
    public Result<MultipartFile> getTaskSummary(@RequestParam Integer taskId) {
        if (taskId == null) {
            return Result.fail(400, "taskId不能为空");
        }
        try {
            MultipartFile summaryFile = detectionRecordService.getSummaryFileByTaskId(taskId);
            return Result.success(summaryFile);
        } catch (RuntimeException ex) {
            return Result.fail(500, "生成任务总结失败，请稍后重试");
        }
    }
    ```

- **Service层**：`DetectionRecordService.java`

    ```Java
    
    @Override
    public MultipartFile getSummaryFileByTaskId(Integer taskId) {
        List<DetectFileRecord> records = getRecordsByTaskId(taskId);
        Integer recordsLength = records.size();
        // 需在此基础上扩展实现
    }
    ```

### 3. 约束条件

- **禁止修改/删除**已有的服务于其他功能的类/函数，仅可新增类/函数、在配置文件中新增配置。

---

## 三、核心业务流程

1. **获取任务数据**：根据`taskId`查询`detect_task`和`detect_file_record`，获取任务信息及所有检测文件记录。

2. **判断数据类型**：根据`detect_file_record`的`media_type`（IMAGE/VIDEO）和`detect_task`的`mode_type`（RGB/IR/FUSION），区分处理逻辑。

3. **处理检测文件**：

    - 下载原始图/结果图、JSON结果文件。

    - 解析JSON数据，提取检测目标信息。

4. **AI分析**：将所有检测目标的JSON数据整合，调用`difyservice.streamChat`方法，分析车辆聚集位置和类别数量。

5. **生成Markdown**：根据处理结果（图片/视频帧、AI分析结论），构建Markdown格式的报告内容。

6. **Markdown转PDF**：将Markdown转换为PDF文件。

7. **存储与返回**：将PDF上传至云端存储，更新`detect_task_report`表，并返回PDF文件。

---

## 四、详细功能需求

### （一）单场景图片处理

#### 1. 图片嵌入规则

- **单模态（RGB/IR）**：在PDF中放置2张图（原图 + 检测结果图）。

- **双模态（FUSION）**：在PDF中放置3张图（RGB原图 + IR原图 + 融合结果图）。

    - 图片URL从`detect_file_record`的`original_rgb_url`、`original_ir_url`、`result_rgb_url`、`result_ir_url`、`result_fusion_url`中获取。

#### 2. JSON解析

图片JSON格式示例：

```JSON

{
  "rgb_detections": [
    {
      "className": "car",
      "confidence": 0.887,
      "x1": 446.1, "y1": 569.8,
      "x2": 472.7, "y2": 569.5,
      "x3": 472.0, "y3": 510.3,
      "x4": 445.4, "y4": 510.6
    }
    // 更多检测目标...
  ]
}
```

需解析`className`（类别）、`x1/y1/x2/y2/x3/y3/x4/y4`（坐标）。

#### 3. AI提示词构建

将解析后的JSON数据发送给AI，提示词需包含以下要求：

- **位置分析**：将图片划分为9个区域（左侧、左上、右上、右侧、左下、右下、中间、左中、右中），根据目标坐标判断车辆聚集在哪些区域。

- **数量统计**：统计各类别车辆（如`car`、`freight car`、`bus`等）的总数。

- 提示词示例：

    ```Plain Text
    
    请根据以下检测数据，分析图片中车辆的聚集位置和类别数量：
    1. 位置区域定义：左侧、左上、右上、右侧、左下、右下、中间、左中、右中。
    2. 需输出：
       - 车辆主要聚集在哪些区域？
       - 各类别车辆的数量统计（如car: 10辆, freight car: 2辆）。
    检测数据：[粘贴解析后的JSON数据]
    ```

---

### （二）多场景图片处理

- 对每个场景的图片，**单独执行“单场景图片处理”的图片嵌入和JSON解析步骤**。

- **AI调用仅1次**：将所有场景的JSON数据整合后，一次性发送给AI分析（提示词需说明是多场景数据，需分别分析每个场景的位置和数量）。

- 所有场景的图片和AI分析结论需整合到同一个PDF中。

---

### （三）单场景视频处理

#### 1. 视频帧提取

- 从`detect_file_record`获取视频URL，**间隔3秒取1帧图片**（需记录帧号`frameId`）。

- 将提取的帧图片嵌入PDF中（需标注帧号）。

#### 2. JSON解析

视频JSON格式示例：

```JSON

{
  "fusion_detections": [
    {
      "frameId": 1,
      "objects": [
        {
          "className": "feright_car",
          "confidence": 0.864,
          "x1": 689.8, "y1": 372.6,
          "x2": 691.4, "y2": 333.4,
          "x3": 483.1, "y3": 325.0,
          "x4": 481.5, "y4": 364.3
        }
      ]
    }
    // 更多帧...
  ]
}
```

需解析`frameId`（帧号）、`objects`中的`className`（类别）和坐标。

#### 3. AI提示词构建

将提取的帧数据整合后，**一次性发送给AI**，提示词需包含以下要求：

- 分析每个关键帧的车辆聚集位置（区域定义同图片）。

- 统计整个视频中各类别车辆的总数量。

- 提示词示例：

    ```Plain Text
    
    请根据以下视频帧检测数据，分析车辆聚集位置和类别数量：
    1. 位置区域定义：左侧、左上、右上、右侧、左下、右下、中间、左中、右中。
    2. 需输出：
       - 每个关键帧的车辆聚集区域。
       - 整个视频中各类别车辆的总数量。
    检测数据：[粘贴解析后的帧JSON数据]
    ```

---

## 五、技术实现要求

### 1. 新增类/函数

- **PDF生成工具类**：`TaskPdfGenerator.java`，负责Markdown构建、Markdown转PDF。

- **AI分析服务类**：`TaskAiAnalysisService.java`，负责调用`difyservice.streamChat`。

- **文件处理工具类**：`FileDownloadUtil.java`，负责下载图片/JSON文件。

- **Service层扩展**：在`DetectionRecordService`中新增私有方法（如`processImageRecord`、`processVideoRecord`、`generateMarkdown`等），或新增`TaskSummaryService.java`独立实现。

### 2. 配置文件

- 在`application.yml`中新增配置：

    - PDF生成工具配置（如Markdown转PDF的库参数）。

### 3. Markdown转PDF方案

推荐使用以下方式之一（需确保中文支持良好）：

- **Flexmark + Flying Saucer**：Markdown转HTML，再转PDF。

- **iText 7 + pdfHTML**：直接HTML转PDF（需先将Markdown转HTML）。

- **OpenPDF**：轻量级PDF生成库。

### 4. 异常处理

- 文件下载失败、JSON解析失败、AI调用失败、PDF生成失败等场景，需抛出`RuntimeException`，由Controller统一捕获返回错误信息。

---
### 5.云端存储
- 云端存储还是使用已经实现的minio服务，生成PDF后上传至minio，并将URL存储到`detect_task_report`表中。
## 六、交付物要求

1. 完整的Java代码（新增类/函数、配置文件）。

2. 代码注释清晰，关键逻辑需说明。

3. 确保与现有代码结构兼容，无冲突。