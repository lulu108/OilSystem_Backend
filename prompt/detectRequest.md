# 无人机检测系统检测模块（V2.0 精准版）增量开发

这是一份**更精准、逻辑更闭环**的提示词。我把**单文件实时返回**和**文件夹异步邮件+ZIP**做了明确的切割，并增加了 ZIP 打包的具体实现逻辑。

---

# 无人机检测系统 - 检测模块增量开发 Prompt (V2.0 精准版)

## ⚠️ 最高红线规则

**以下文件的方法是禁区，只能读取其逻辑，绝对不能修改或删除其方法内容，但是可以在里面新增方法：**

1. `MailQueueListener.java`

2. `RabbitConfiguration.java`

3. `MinioServiceImpl.java`

4. `MinioConfig.java`

如果需要补充 RabbitMQ 队列或 MinIO 工具方法，在这些类里面进行新增函数或者新增一个 Java 类来实现。

---

## 1. 核心需求定性（关键！必须先理解）

我们的系统有**两种完全不同的业务场景**，代码路径要分开：

| 场景                       | 前端交互                                          | 后端处理                   | 结果通知方式                                         |
| -------------------------- | ------------------------------------------------- | -------------------------- | ---------------------------------------------------- |
| **场景 A：单个文件检测**   | 前端上传 1 个文件，提交后**需要等待**             | 异步处理，但前端会轮询状态 | **通过 API 接口返回**结果 URL                        |
| **场景 B：文件夹批量检测** | 前端上传 N 个文件，提交后**立即返回**“任务已提交” | 后台异步慢慢跑             | **通过邮件发送**，且邮件里只有**1个 ZIP 压缩包链接** |

---

## 2. 数据库设计（只读）

### 2.1 任务主表 (`detect_task`)

```SQL
CREATE TABLE `detect_task` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `account_id` INT NOT NULL,
  `batch_id` VARCHAR(64) NOT NULL UNIQUE COMMENT 'UUID',
  `task_name` VARCHAR(255),
  `mode_type` VARCHAR(20) NOT NULL COMMENT 'RGB, IR, FUSION',
  `total_count` INT DEFAULT 0,
  `success_count` INT DEFAULT 0,
  `fail_count` INT DEFAULT 0,
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, PROCESSING, COMPLETED, PARTIAL, FAILED',
  `notify_email` VARCHAR(255) COMMENT '如果是文件夹/批量任务，这里有值；单文件可为空',
  `result_zip_url` VARCHAR(500) DEFAULT NULL COMMENT '【新增】批量任务最终的ZIP包下载地址',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

*注意：请在 Entity 里增加 * *`resultZipUrl`* * 字段。*

### 2.2 文件明细表 (`detect_file_record`)

```SQL
CREATE TABLE `detect_file_record` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `task_id` INT NOT NULL,
  `file_name` VARCHAR(255) DEFAULT NULL COMMENT '【新增】原始文件名，用于打包展示',
  `media_type` VARCHAR(20) NOT NULL COMMENT 'IMAGE, VIDEO',
  `original_rgb_url` VARCHAR(500),
  `original_ir_url` VARCHAR(500),
  `result_rgb_url` VARCHAR(500),
  `result_ir_url` VARCHAR(500),
  `result_fusion_url` VARCHAR(500),
  `json_result_url` VARCHAR(500),
  `detect_count` INT DEFAULT 0,
  `status` VARCHAR(20) NOT NULL DEFAULT 'PROCESSING',
  `error_msg` TEXT,
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

*注意：请在 Entity 里增加 * *`fileName`* * 字段。*

---

## 3. 需要新增的代码清单与详细逻辑

### 3.1 消息队列补充

**新增文件**: `DetectionRabbitConfig.java`

- 新增 Queue: `detection.task.queue` (持久化)

- 新增 Queue: `detection.zip.queue` (用于触发 ZIP 打包)

- 新增 DirectExchange: `detection.direct`

- 绑定相应的 Routing Key。

### 3.2 消息体 DTOs

**新增文件**: `DetectionTaskMessage.java` (单个文件检测任务)

```Java
@Data
public class DetectionTaskMessage {
    private Long recordId;
    private Integer taskId;
    private String batchId; // 用于后续回调
    private String modeType;
    private String mediaType;
    private String rgbUrl;
    private String irUrl;
    private Boolean isBatch; // 【重要】标记是否属于批量/文件夹任务
}
```

**新增文件**: `DetectionZipMessage.java` (触发 ZIP 打包任务)

```Java
@Data
public class DetectionZipMessage {
    private Integer taskId;
    private String notifyEmail;
}
```

### 3.3 核心 Controller

**新增文件**: `DetectionController.java`

提供两个接口：

#### 接口 1: 提交任务 (统一入口)

- **URL**: `POST /api/detection/submit`

- **请求体 DTO**: 包含 `List<FileInfo> files`, `modeType`, `notifyEmail`。

- **逻辑**:

    1. 生成 `batchId` (UUID)。

    2. 判断是**单文件** (`files.size() == 1`) 还是**批量** (`files.size() > 1`)。

    3. 插入 `detect_task` 记录。

        - 如果是批量，`notify_email` 必须有值。

        - `total_count` = 文件数量。

    4. 遍历 `files`，批量插入 `detect_file_record`。

    5. **Redis 初始化**：

        - Key: `task:{batchId}:total` = N

        - Key: `task:{batchId}:finished` = 0

    6. **发送 MQ 消息**：

        - 循环给每个文件发一条 `DetectionTaskMessage` 到 `detection.task.queue`。

        - 注意：消息里带上 `isBatch` 标记。

    7. **返回**: `batchId`。

#### 接口 2: 查询任务状态 (给前端轮询用)

- **URL**: `GET /api/detection/result/{batchId}`

- **逻辑**:

    1. 根据 `batchId` 查询 `detect_task`。

    2. 如果是**单文件**且状态是 `COMPLETED`：

        - 关联查询 `detect_file_record`。

        - 把 `result_*_url`, `json_result_url`, `detect_count` 一起返回给前端。

    3. 如果是**批量任务**：

        - 只返回状态 (`PROCESSING`/`COMPLETED`) 和进度百分比。

        - **不要**返回具体的 URL 列表。

### 3.4 检测任务消费者

**新增文件**: `DetectionTaskConsumer.java`

监听 `detection.task.queue`，逻辑如下：

1. 收到 `DetectionTaskMessage msg`。

2. **路由 Python 地址**：

    - `RGB` 或 `IR` -> `http://localhost:5000/detect`

    - `FUSION` -> `http://localhost:5001/detect`
注意，这些python端的路由信息可以写在 `application.yml` 与`application-produce.yml`里，使用注入方式。

3. **HTTP 请求**：使用 `RestTemplate` 发送 JSON (协议见第 4 节)。

4. **更新数据库**：

    - 成功：更新 `detect_file_record` 的所有 result URL, count, status='SUCCESS'。

    - 失败：更新 status='FAILED', error_msg。

5. **Redis 计数 + 判断完成**：

    - 执行 `RedisUtil.incr("task:" + msg.getBatchId() + ":finished")`。

    - 获取 `total` 和 `finished`。

    - **如果 ** **`finished >= total`**：

        - 更新 `detect_task` 状态。

        - **判断分支**：

            - **分支 A (单文件 ** **`isBatch=false`** **)**：

                - 任务结束，不需要发邮件，不需要打包。前端会通过轮询接口自己拿结果。

            - **分支 B (批量任务 ** **`isBatch=true`** **)**：

                - 发送 `DetectionZipMessage` 到 `detection.zip.queue`。

### 3.5 ZIP 打包与邮件消费者 (新增)

**新增文件**: `DetectionZipConsumer.java`

监听 `detection.zip.queue`，逻辑如下：

1. 收到 `DetectionZipMessage zipMsg`。

2. 根据 `zipMsg.getTaskId()` 查询所有 `detect_file_record` 列表。

3. **创建临时 ZIP 文件**：

    - 使用 `java.util.zip.ZipOutputStream`。

    - 遍历记录：

        - 如果有 `result_fusion_url`，下载该文件，写入 ZIP，命名为 `result_{fileName}.jpg/mp4`。

        - 如果有 `json_result_url`，下载该文件，写入 ZIP，命名为 `data_{fileName}.json`。

        - (如果是单模态，就下载对应的 RGB 或 IR 结果)。

4. **上传 ZIP 到 MinIO**：

    - 调用现有的 `MinioService`，把 ZIP 传上去。

    - 获取 URL。

5. **更新数据库**：

    - 更新 `detect_task.result_zip_url`。

6. **触发邮件**：

    - 这里不要直接发邮件。

    - 调用你现有的邮件逻辑，把 `result_zip_url` 放到邮件内容里发送给 `zipMsg.getNotifyEmail()`。

---

## 4. Python 接口协议 (JSON)

### Request (Java -> Python)

```JSON
{
  "mode_type": "FUSION",
  "media_type": "IMAGE",
  "rgb_url": "http://minio/xxx.jpg",
  "ir_url": "http://minio/xxx.jpg"
}
```

### Response (Python -> Java)

```JSON
{
  "code": 200,
  "data": {
    "result_rgb_url": null,
    "result_ir_url": null,
    "result_fusion_url": "http://minio/out.jpg",
    "json_result_url": "http://minio/out.json",
    "detect_count": 5
  }
}
```

---

## 5. 开发建议顺序

1. 先生成 Entity, Mapper, Service。

2. 写 Controller 提交任务。

3. 写 `DetectionTaskConsumer` 调 Python。

4. 写 `DetectionZipConsumer` 打包。

5. 写 Controller 查询接口。

现在，请开始编写代码。