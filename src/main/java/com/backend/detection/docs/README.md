# Detection 模块说明

## 1. 模块定位与架构

`detection` 模块是当前项目的核心业务模块，负责检测任务提交、任务记录查询、结果查询、异步执行、进度缓存、压缩打包、邮件通知以及 Python 检测服务接入。

当前模块采用典型的“接口层 + 应用层 + 领域层 + 基础设施层 + MQ 层”结构：

- `controller`：对外提供检测任务提交与查询接口
- `application`：组织任务创建、执行、交付、查询等业务流程
- `domain`：定义检测任务、文件记录和仓储接口
- `infrastructure`：MySQL 持久化、Python 服务调用、进度缓存、消息发布
- `mq`：RabbitMQ 消费者与消息体
- `config`：检测参数和 RabbitMQ 配置

主链路可分为两类：

```text
同步查询链路
  HTTP -> controller -> DetectionQueryApplicationService -> repository -> MySQL

异步执行链路
  HTTP -> controller -> DetectionTaskApplicationService -> repository -> publisher
  -> RabbitMQ consumer -> DetectionExecutionApplicationService
  -> PythonDetectionGateway / storage / report / mail
```

## 2. 现有接口与功能

### 任务提交与结果接口

- `POST /api/detection/submit`
  - 功能：提交一个新的检测任务
  - 逻辑：校验请求 -> 创建任务与文件记录 -> 发布异步消息 -> 返回 `batchId`

- `GET /api/detection/result/{batchId}`
  - 功能：根据批次号查询检测结果
  - 逻辑：查询任务主表与文件明细，组装为 `DetectionResultResponse`

### 记录查询接口

- `GET /api/detection/record/all`
  - 功能：分页查询某个账户下的检测任务
  - 逻辑：`DetectionQueryApplicationService.getTasksByAccountId(...)`

- `GET /api/detection/record/allTasks`
  - 功能：分页查询全量检测任务
  - 逻辑：`DetectionQueryApplicationService.getAllTasks(...)`

- `GET /api/detection/record/files`
  - 功能：根据 `taskId` 查询任务文件明细
  - 逻辑：`DetectionQueryApplicationService.getRecordsByTaskId(...)`

- `GET /api/detection/record/tasks/summary`
  - 功能：生成或获取任务总结文件
  - 逻辑：`DetectionQueryApplicationService.getSummaryFileByTaskId(...)`
  - 说明：当前链路依赖报告/AI 能力，运行时可失败

### 非 HTTP 核心能力

- RabbitMQ 任务消费
- 调用 Python 检测服务
- 使用 Redis 记录任务进度
- 发送压缩包与邮件通知
- 与 `report`、`storage` 模块联动生成总结和归档结果

## 3. 文件结构详细说明

```text
detection
├─ application
│  ├─ DetectionDeliveryApplicationService.java
│  ├─ DetectionExecutionApplicationService.java
│  ├─ DetectionQueryApplicationService.java
│  ├─ DetectionTaskApplicationService.java
│  └─ dto
│     ├─ DetectionPythonRequest.java
│     ├─ DetectionPythonResponse.java
│     └─ DetectionPythonResponseData.java
├─ config
│  ├─ DetectionProperties.java
│  └─ DetectionRabbitConfig.java
├─ controller
│  ├─ DetectionController.java
│  ├─ DetectionRecordController.java
│  ├─ request
│  │  ├─ DetectionFileInfo.java
│  │  └─ DetectionSubmitRequest.java
│  └─ response
│     ├─ DetectionFileResult.java
│     └─ DetectionResultResponse.java
├─ domain
│  ├─ model
│  │  ├─ DetectFileRecord.java
│  │  └─ DetectTask.java
│  └─ repository
│     ├─ DetectFileRecordRepository.java
│     └─ DetectTaskRepository.java
├─ infrastructure
│  ├─ messaging
│  │  └─ DetectionMessagePublisher.java
│  ├─ persistence
│  │  ├─ DetectFileRecordRepositoryImpl.java
│  │  ├─ DetectTaskRepositoryImpl.java
│  │  └─ mapper
│  │     ├─ DetectFileRecordMapper.java
│  │     └─ DetectTaskMapper.java
│  ├─ progress
│  │  └─ TaskProgressCache.java
│  └─ python
│     └─ PythonDetectionGateway.java
├─ mq
│  ├─ DetectionMailMessage.java
│  ├─ DetectionTaskConsumer.java
│  ├─ DetectionTaskMessage.java
│  ├─ DetectionZipConsumer.java
│  ├─ DetectionZipMessage.java
│  └─ MailQueueListener.java
└─ docs
   └─ README.md
```

各目录职责说明：

- `application`：整个检测用例的流程编排中心
- `config`：检测接口地址、批量限制、队列配置
- `controller`：任务提交和结果查询 HTTP 入口
- `domain`：定义检测任务与文件记录模型
- `infrastructure/messaging`：向 MQ 投递任务
- `infrastructure/persistence`：检测任务和文件记录持久化
- `infrastructure/progress`：任务执行过程中的进度缓存
- `infrastructure/python`：调用外部 Python 检测服务
- `mq`：真正消费队列并推进执行、压缩、邮件发送

## 4. 当前实现特点

- 这是当前最重的业务模块，既有同步查询也有异步执行
- 模块边界已经比旧单目录方案清晰，但内部仍然承担了较多职责
- 后续重构可以继续把“任务编排”“外部检测调用”“投递交付”“结果聚合”拆成更稳定的子模块
