# 检测模块文档

## 模块范围

`detection` 是当前系统的核心业务模块，负责检测任务生命周期。

拆分后建议结构：

```text
detection/
  controller/
  application/
  domain/
  infrastructure/
  mq/
```

## 当前实现方式

当前主要类：

- [DetectionController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionController.java)
- [DetectionRecordController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionRecordController.java)
- [DetectionTaskConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionTaskConsumer.java)
- [DetectionZipConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionZipConsumer.java)
- [DetectTask.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/DetectTask.java)
- [DetectFileRecord.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/DetectFileRecord.java)

## 原本的运作模式

### 提交任务

```mermaid
flowchart LR
    A[Client] --> B[DetectionController.submit]
    B --> C[DetectTaskMapper]
    B --> D[DetectFileRecordMapper]
    B --> E[(Redis)]
    B --> F[RabbitMQ]
```

### 执行任务

```mermaid
flowchart LR
    A[RabbitMQ] --> B[DetectionTaskConsumer]
    B --> C[Python Detection Service]
    B --> D[DetectFileRecordMapper]
    B --> E[DetectTaskMapper]
    B --> F[(Redis)]
    B --> G[DetectionZipConsumer]
```

### 当前问题

- `DetectionController` 过重
- `DetectionTaskConsumer` 过重
- 业务调度分散在 Controller、Consumer、Mapper 操作之间
- Redis key 和 MQ 消息细节直接暴露在业务入口里

## 重构后的内部子域

### 1. `task`

负责：

- 提交检测任务
- 创建任务记录
- 创建文件记录
- 初始化进度信息

核心调度：

- `DetectionTaskApplicationService`

### 2. `execution`

负责：

- 消费检测消息
- 调用 Python 检测服务
- 回写检测结果
- 推进任务状态

核心调度：

- `DetectionExecutionApplicationService`

### 3. `record`

负责：

- 查询任务列表
- 查询文件列表
- 查询检测进度

核心调度：

- `DetectionQueryApplicationService`

### 4. `delivery`

负责：

- 生成 ZIP
- 上传 ZIP
- 邮件通知

核心调度：

- `DetectionDeliveryApplicationService`

## 重构后的职责划分

### `controller`

- 接收检测请求
- 参数校验
- 调 application service

### `application`

- 编排检测主链路
- 统一协调 Repository、Redis、MQ、Python Gateway、Storage Gateway

### `domain`

- `DetectTask`
- `DetectFileRecord`
- 状态枚举
- 检测领域规则

### `infrastructure`

- Mapper
- Redis 进度缓存
- Python 检测服务 Gateway
- MQ Publisher

### `mq`

- Message 定义
- Consumer 入口

## 重构后的运作方式

```mermaid
flowchart TB
    client[Client] --> controller[detection.controller]
    controller --> taskApp[DetectionTaskApplicationService]

    taskApp --> taskRepo[(DetectTask Repository)]
    taskApp --> fileRepo[(DetectFileRecord Repository)]
    taskApp --> progress[(TaskProgressCache)]
    taskApp --> publisher[Detection MQ Publisher]

    rabbit[RabbitMQ] --> consumer[DetectionTaskConsumer]
    consumer --> execApp[DetectionExecutionApplicationService]
    execApp --> py[PythonDetectionGateway]
    execApp --> taskRepo
    execApp --> fileRepo
    execApp --> progress
    execApp --> zipPublisher[ZIP MQ Publisher]

    rabbit --> zipConsumer[DetectionZipConsumer]
    zipConsumer --> deliveryApp[DetectionDeliveryApplicationService]
    deliveryApp --> storage[storage.application]
    deliveryApp --> mail[Mail Sender]
```

## 目标效果

- 检测任务链路变成一个完整模块
- Controller 和 Consumer 只做入口适配
- 所有核心调度集中到 `application`
- 后续新增“任务取消”“重试”“优先级调度”等功能时，有明确落点
