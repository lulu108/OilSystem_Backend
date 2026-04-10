# 重构实施方案

## 文档目标

这份文档不是方向性建议，而是当前仓库可以直接执行的重构实施手册。目标是把当前按技术层平铺的 Spring Boot 单体，重构为“单体内按业务域分层”的结构，并且细化到模块、类、职责、执行顺序、提交粒度和验收标准。

本文档覆盖：

- 为什么必须重构
- 最终目标结构
- 当前类与目标结构的映射关系
- 各业务域的类设计
- 分阶段执行计划
- 每一阶段的建议提交粒度
- 风险点、回滚策略、验收标准

## 当前问题定义

当前项目的主要问题不是功能不足，而是业务复杂度已经明显超出“按技术层平铺”的结构承载能力。

当前目录基本是：

```text
com.backend
  config
  controller
  entity
  filter
  listen
  mapper
  mq
  service
  utils
```

这会带来几个直接问题：

1. 业务边界不清晰
- 账户、检测、AI、对象存储、报告、MQ 都混在同一层目录
- 新需求进来后，很难第一时间判断代码应该放在哪个业务边界下

2. Controller 与 MQ Consumer 过重
- [DetectionController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionController.java) 直接编排任务创建、Redis、MQ
- [DetectionTaskConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionTaskConsumer.java) 直接推进任务状态机

3. Service 职责失控
- `service` 中既有业务编排，也有技术适配
- `utils` 中实际混入了 PDF、Dify、下载器、JWT 等带业务含义的能力

4. 账户能力边界不合理
- 登录、注册、验证码、密码重置、头像、资料维护全部围绕同一张账户表
- 继续拆成 `auth` 和 `account` 两个模块，只会制造文档边界，不会真正降低实现耦合

5. 后续演进成本持续升高
- 检测链路已经接入 MySQL、Redis、RabbitMQ、MinIO、Python 服务、AI、PDF
- 如果还按现状扩展，后续维护和重构成本只会继续上升

## 重构原则

1. 先整理结构，再重写逻辑
- 第一轮重点是“归位”和“解耦”
- 不一开始就重写全部业务逻辑

2. 先做逻辑模块化，再考虑物理模块化
- 先在单体应用内完成业务域拆分
- 等边界稳定后，再考虑 Maven 多模块

3. 先抽应用服务，再抽基础设施适配
- 先让 Controller 和 Consumer 变薄
- 再把 Redis、MinIO、Dify、Python、JWT 等实现细节下沉到 infrastructure

4. 小步提交，可随时回滚
- 每一个阶段都要能单独编译
- 每一阶段都要能单独提交

5. 不改变对外契约
- 第一轮重构不主动改变 API 路径
- 不主动改数据库表结构
- 不主动改 MQ 消息协议
- 不主动改配置键名

## 最终目标结构

```text
src/main/java/com/backend
  common/
    config/
    security/
    exception/
    response/
    util/

  account/
    controller/
    application/
      dto/
    domain/
      model/
      service/
      repository/
      enums/
    infrastructure/
      persistence/
      security/
      cache/
      storage/
      messaging/

  detection/
    controller/
    application/
      dto/
    domain/
      model/
      service/
      repository/
      enums/
    infrastructure/
      persistence/
      progress/
      python/
      messaging/
    mq/

  report/
    controller/
    application/
      dto/
    domain/
      model/
      repository/
    infrastructure/
      persistence/
      renderer/
      media/
      gateway/

  ai/
    controller/
    application/
      dto/
    domain/
      model/
      repository/
    infrastructure/
      persistence/
      dify/
      doubao/

  storage/
    application/
    infrastructure/
      minio/
```

## 各层职责定义

### `controller`

- 只接收 HTTP 请求
- 只做轻量参数校验
- 只调用 application service
- 只返回响应

### `application`

- 承担跨对象业务编排
- 负责调用 domain 和 infrastructure
- 是模块内部的调度中心

### `domain`

- 存放聚合根、领域对象、领域服务、仓储接口、枚举
- 不依赖 Spring MVC、MQ、Redis、MinIO、Dify 之类的实现

### `infrastructure`

- 放 Mapper、缓存、三方网关、对象存储、消息发送器等实现
- 用来承接所有技术细节

### `mq`

- 放消息模型和消费者入口
- Consumer 只负责把消息转交给 application service

## 当前代码到目标结构的映射

## 一、公共层 `common`

### 迁移到 `common.config`

- [AIConfig.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/AIConfig.java)
- [AsyncConfig.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/AsyncConfig.java)
- [MybatisPlusConfig.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/MybatisPlusConfig.java)
- [RestTemplateConfig.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/RestTemplateConfig.java)
- [WebConfiguration.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/WebConfiguration.java)

### 迁移到 `common.security`

- [SecurityConfiguration.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/SecurityConfiguration.java)
- [JwtAuthorizeFilter.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/filter/JwtAuthorizeFilter.java)
- [JwtUtils.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/JwtUtils.java)
- [CorsFilter.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/filter/CorsFilter.java)

### 迁移到 `common.response`

- [Result.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/commom/Result.java)

### 迁移到 `common.util`

- [Const.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/Const.java)
- [FlowUtils.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/FlowUtils.java)
- [JsonUtil.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/JsonUtil.java)

## 二、账户域 `account`

账户域合并原来的 `auth` 和 `account` 两类职责。

### 现有类

- [AuthorizeController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AuthorizeController.java)
- [AccountController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AccountController.java)
- [AccountServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/AccountServiceImpl.java)
- [AccountMapper.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mapper/AccountMapper.java)
- [Account.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/Account.java)

### 目标类设计

#### Controller

- `AuthController`
  承接登录、注册、验证码、密码重置
- `AccountProfileController`
  承接头像上传、资料查询、资料更新、登录后密码修改

#### Application

- `AuthenticationApplicationService`
  负责登录编排、账号状态检查、密码校验、Token 签发
- `RegistrationApplicationService`
  负责注册编排、验证码校验、账户初始化
- `VerificationCodeApplicationService`
  负责验证码发送、频控、校验
- `PasswordResetApplicationService`
  负责找回密码流程
- `AccountProfileApplicationService`
  负责账户资料查询、更新、头像上传
- `AccountCredentialApplicationService`
  负责登录后修改密码

#### Domain

- `Account`
  账户聚合根
- `AccountProfile`
  资料信息视图
- `AccountCredential`
  凭证信息视图
- `VerificationCode`
  验证码值对象
- `AccountDomainService`
  领域组合规则
- `PasswordPolicyService`
  密码规则
- `VerificationCodeDomainService`
  验证码规则
- `AccountRepository`
  领域仓储接口
- `AccountStatus`
- `VerifyCodeType`

#### Infrastructure

- `AccountRepositoryImpl`
- `AccountMapper`
- `AccountDetailsService`
- `TokenIssuer`
- `TokenReader`
- `VerificationCodeCache`
- `LoginThrottleCache`
- `AccountAvatarStorageGateway`
- `VerifyCodeSender`

### 迁移建议

- [AuthorizeController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AuthorizeController.java)
  迁移到 `account.controller.AuthController`
- [AccountController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AccountController.java)
  迁移到 `account.controller.AccountProfileController`
- [Account.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/Account.java)
  迁移到 `account.domain.model.Account`
- [AccountMapper.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mapper/AccountMapper.java)
  迁移到 `account.infrastructure.persistence.mapper.AccountMapper`
- [AccountServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/AccountServiceImpl.java)
  拆成上述 application、security、persistence 类

## 三、检测域 `detection`

### 现有类

- [DetectionController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionController.java)
- [DetectionRecordController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionRecordController.java)
- [DetectTask.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/DetectTask.java)
- [DetectFileRecord.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/DetectFileRecord.java)
- [DetectTaskMapper.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mapper/DetectTaskMapper.java)
- [DetectFileRecordMapper.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mapper/DetectFileRecordMapper.java)
- [DetectionTaskMessage.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mq/DetectionTaskMessage.java)
- [DetectionZipMessage.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mq/DetectionZipMessage.java)
- [DetectionMailMessage.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mq/DetectionMailMessage.java)
- [DetectionTaskConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionTaskConsumer.java)
- [DetectionZipConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionZipConsumer.java)
- [MailQueueListener.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/MailQueueListener.java)

### 目标类设计

#### Controller

- `DetectionTaskController`
  负责提交检测任务
- `DetectionRecordController`
  负责查询任务、文件、进度

#### Application

- `DetectionTaskApplicationService`
  创建任务、创建文件记录、初始化进度、发送任务消息
- `DetectionExecutionApplicationService`
  消费检测消息、调用 Python、更新任务与文件结果
- `DetectionQueryApplicationService`
  查询任务列表、任务详情、文件结果、进度
- `DetectionDeliveryApplicationService`
  构建 ZIP、上传 ZIP、发送通知

#### Domain

- `DetectTask`
- `DetectFileRecord`
- `DetectionTaskStatus`
- `DetectionFileStatus`
- `DetectTaskRepository`
- `DetectFileRecordRepository`
- `DetectionTaskDomainService`

#### Infrastructure

- `DetectTaskRepositoryImpl`
- `DetectFileRecordRepositoryImpl`
- `TaskProgressCache`
- `PythonDetectionGateway`
- `DetectionMessagePublisher`
- `DetectionMailGateway`

#### MQ

- `DetectionTaskMessage`
- `DetectionZipMessage`
- `DetectionMailMessage`
- `DetectionTaskConsumer`
- `DetectionZipConsumer`
- `MailQueueListener`

## 四、报告域 `report`

### 现有类

- [DetectTaskReport.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/DetectTaskReport.java)
- [DetectTaskReportMapper.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mapper/DetectTaskReportMapper.java)
- [DefaultTaskSummaryGenerator.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/report/application/DefaultTaskSummaryGenerator.java)
- [TaskAiAnalysisServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/TaskAiAnalysisServiceImpl.java)
- [TaskPdfGenerator.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/TaskPdfGenerator.java)
- [VideoFrameExtractor.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/VideoFrameExtractor.java)
- [FileDownloadUtil.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/FileDownloadUtil.java)
- [SimpleMultipartFile.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/SimpleMultipartFile.java)

### 目标类设计

#### Application

- `TaskSummaryApplicationService`
  负责任务总结全流程编排
- `TaskReportQueryApplicationService`
  负责报告查询

#### Domain

- `DetectTaskReport`
- `TaskReportRepository`

#### Infrastructure

- `TaskReportRepositoryImpl`
- `TaskReportPdfRenderer`
- `TaskVideoFrameExtractor`
- `TaskAnalysisGateway`
- `TaskReportStorageGateway`
- `TaskEvidenceDownloader`

## 五、AI 域 `ai`

### 现有类

- [DifyController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DifyController.java)
- [ChatHistory.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/ChatHistory.java)
- [ChatHistoryMapper.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/mapper/ChatHistoryMapper.java)
- [DifyServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/DifyServiceImpl.java)
- [DifyClient.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/DifyClient.java)
- [DoubaoAIClient.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/DoubaoAIClient.java)

### 目标类设计

#### Controller

- `ChatController`

#### Application

- `ChatApplicationService`
- `ChatHistoryApplicationService`

#### Domain

- `ChatHistory`
- `ChatHistoryRepository`

#### Infrastructure

- `ChatHistoryRepositoryImpl`
- `DifyGateway`
- `DoubaoGateway`

## 六、存储域 `storage`

### 现有类

- [MinioUploadController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/MinioUploadController.java)
- [MinioServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/MinioServiceImpl.java)
- [MinioConfig.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/MinioConfig.java)

### 目标类设计

#### Application

- `ObjectStorageApplicationService`
- `UploadPresignApplicationService`

#### Infrastructure

- `MinioObjectStorage`
- `MinioPresignService`

## 模块调度设计

### 账户模块调度

```mermaid
flowchart LR
    client[Client] --> authController[AuthController]
    client --> profileController[AccountProfileController]
    authController --> loginApp[AuthenticationApplicationService]
    authController --> registerApp[RegistrationApplicationService]
    authController --> codeApp[VerificationCodeApplicationService]
    authController --> resetApp[PasswordResetApplicationService]
    profileController --> profileApp[AccountProfileApplicationService]
    profileController --> credentialApp[AccountCredentialApplicationService]
    loginApp --> accountRepo[AccountRepository]
    registerApp --> accountRepo
    codeApp --> codeCache[VerificationCodeCache]
    profileApp --> avatarGateway[AccountAvatarStorageGateway]
```

### 检测模块调度

```mermaid
flowchart LR
    submit[DetectionTaskController] --> taskApp[DetectionTaskApplicationService]
    taskApp --> taskRepo[DetectTaskRepository]
    taskApp --> fileRepo[DetectFileRecordRepository]
    taskApp --> progress[TaskProgressCache]
    taskApp --> publisher[DetectionMessagePublisher]

    mq[DetectionTaskConsumer] --> execApp[DetectionExecutionApplicationService]
    execApp --> py[PythonDetectionGateway]
    execApp --> taskRepo
    execApp --> fileRepo
    execApp --> progress

    zipMq[DetectionZipConsumer] --> deliveryApp[DetectionDeliveryApplicationService]
    deliveryApp --> taskRepo
    deliveryApp --> storage[storage.application]
    deliveryApp --> mail[DetectionMailGateway]
```

### 报告模块调度

```mermaid
flowchart LR
    controller[DetectionRecordController / ReportController] --> summaryApp[TaskSummaryApplicationService]
    summaryApp --> taskRepo[DetectTaskRepository]
    summaryApp --> reportRepo[TaskReportRepository]
    summaryApp --> downloader[TaskEvidenceDownloader]
    summaryApp --> analysis[TaskAnalysisGateway]
    summaryApp --> extractor[TaskVideoFrameExtractor]
    summaryApp --> renderer[TaskReportPdfRenderer]
    summaryApp --> storage[TaskReportStorageGateway]
```

## 分阶段执行计划

## Phase 0：冻结对外契约

### 目标

确保重构期间不引入额外契约变更。

### 动作

1. 冻结接口路径
2. 冻结数据库表结构
3. 冻结 MQ 消息结构
4. 冻结 `application.yml` 配置键名

### 验收标准

- 后续所有提交不得随意修改 API、表结构、MQ 协议

## Phase 1：整理包结构，不改逻辑

### 目标

仅移动类与包，不调整业务行为。

### 动作

1. 新建 `common/account/detection/report/ai/storage` 包目录
2. 按映射关系迁移类
3. 修复 import
4. 确保项目可编译

### 本阶段必须遵守

- 不新增业务逻辑
- 不删除现有方法
- 不改 SQL
- 不改 Controller URL

### 建议提交拆分

1. `重构(structure): 整理 common 与 security 包结构`
2. `重构(structure): 整理 account 包结构`
3. `重构(structure): 整理 detection 包结构`
4. `重构(structure): 整理 report ai storage 包结构`

### 验收标准

- 代码可编译
- 启动类仍是 [DdtBackendApplication.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/DdtBackendApplication.java)
- 原有接口路径不变

## Phase 2：抽 Application Service

### 目标

让 Controller 和 MQ Consumer 变薄，让业务调度集中到 application 层。

### 必改点

#### 2.1 账户域

从 [AccountServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/AccountServiceImpl.java) 中拆出：

- `AuthenticationApplicationService`
- `RegistrationApplicationService`
- `VerificationCodeApplicationService`
- `PasswordResetApplicationService`
- `AccountProfileApplicationService`
- `AccountCredentialApplicationService`

Controller 只保留：

- 参数接收
- 基础校验
- 调用 application service
- 返回结果

#### 2.2 检测提交

把 [DetectionController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionController.java) 中以下逻辑抽走：

- 创建 `DetectTask`
- 创建 `DetectFileRecord`
- 组装 `DetectionTaskMessage`
- 初始化 Redis 进度
- 发送 MQ 消息

落到：

- `DetectionTaskApplicationService.submitTask`

#### 2.3 检测消费

把 [DetectionTaskConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionTaskConsumer.java) 中以下逻辑抽走：

- Python URL 路由
- HTTP 调用
- 成功失败回写
- 完成态判断
- 触发 ZIP 消息

落到：

- `DetectionExecutionApplicationService.handle`

#### 2.4 ZIP 构建

把 [DetectionZipConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionZipConsumer.java) 中以下逻辑抽走：

- 查询记录
- 构建 ZIP
- 上传 MinIO
- 更新 `DetectTask`
- 投递邮件消息

落到：

- `DetectionDeliveryApplicationService.handleZipBuild`

#### 2.5 总结报告

把 [DefaultTaskSummaryGenerator.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/report/application/DefaultTaskSummaryGenerator.java) 拆成：

- `TaskSummaryApplicationService`
- `TaskSummaryAssembler`
- `TaskReportRenderer`
- `TaskAnalysisGateway`

### 建议提交拆分

1. `重构(account): 拆账户应用服务`
2. `重构(detection): 抽检测任务应用服务`
3. `重构(detection): 抽检测执行应用服务`
4. `重构(detection): 抽检测交付应用服务`
5. `重构(report): 抽任务总结应用服务`

### 验收标准

- Controller 方法长度显著下降
- MQ Consumer 只保留消息入口职责
- 业务编排集中到 application 层

## Phase 3：抽基础设施接口和适配器

### 目标

把当前散落在 `utils` 和 `service.impl` 中的第三方系统调用统一收敛到 infrastructure。

### 必改点

#### 3.1 Token 与安全协作

新增：

- `TokenIssuer`
- `TokenReader`
- `AccountDetailsService`

要求：

- 业务层不再直接依赖 `JwtUtils`
- Spring Security 适配类不再承担完整业务编排

#### 3.2 验证码缓存

新增：

- `VerificationCodeCache`
- `LoginThrottleCache`

要求：

- 不再在 Controller 或 Application 里自行拼接 Redis key

#### 3.3 MinIO

把 [MinioServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/MinioServiceImpl.java) 改造成：

- `storage.infrastructure.minio.MinioObjectStorage`

同时定义：

- `storage.application.ObjectStorageApplicationService`

#### 3.4 Dify / 豆包

把：

- [DifyClient.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/DifyClient.java)
- [DoubaoAIClient.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/DoubaoAIClient.java)

收敛为：

- `ai.infrastructure.dify.DifyGateway`
- `ai.infrastructure.doubao.DoubaoGateway`

#### 3.5 Python 检测服务

新增：

- `detection.infrastructure.python.PythonDetectionGateway`

要求：

- 把当前直接 `RestTemplate.postForObject(...)` 的逻辑迁入 gateway

#### 3.6 Redis 任务进度

新增：

- `detection.infrastructure.progress.TaskProgressCache`

负责：

- 设置 total
- 增加 finished
- 查询 finished

### 建议提交拆分

1. `重构(account): 抽 Token 与验证码基础设施`
2. `重构(storage): 抽对象存储适配层`
3. `重构(ai): 抽 AI 网关适配层`
4. `重构(detection): 抽 Python 检测与进度缓存适配层`

### 验收标准

- 业务层不再直接调用第三方 SDK 或 Redis key 细节
- 所有外部能力都能在 infrastructure 中找到落点

## Phase 4：收敛模型与命名

### 目标

让包结构、类名、模型边界更符合业务语义。

### 必改点

1. 区分 Entity / DTO / VO / Command / Result

建议结构：

```text
account/domain/model
account/application/dto
detection/domain/model
detection/application/dto
report/domain/model
report/application/dto
```

2. 删除泛用 `util` 命名

例如：

- `TaskPdfGenerator` 改成 `TaskReportPdfRenderer`
- `VideoFrameExtractor` 改成 `TaskVideoFrameExtractor`
- `DifyClient` 改成 `DifyGateway`

3. 统一状态模型枚举化

把散落的字符串状态统一为枚举，例如：

- `PROCESSING`
- `COMPLETED`
- `FAILED`
- `PARTIAL`

### 验收标准

- 业务模型命名可读
- 状态值不再散落
- request/response/domain/application dto 不再混放

## Phase 5：评估 Maven 多模块

### 目标

在逻辑边界稳定后，再考虑物理模块拆分。

### 何时开始

只有满足以下条件才考虑：

1. 包结构已稳定
2. application 层职责已稳定
3. infrastructure 适配器已抽离
4. 编译、测试、启动链路都稳定

### 推荐多模块结构

```text
ddt-app
ddt-common
ddt-account
ddt-detection
ddt-report
ddt-ai
ddt-storage
```

### 当前不建议立刻做的原因

- 当前仍处在逻辑边界重建阶段
- 现在直接拆 Maven 模块，会把现有耦合复制到模块边界上

## 详细执行清单

## Sprint 1：结构归位

### 任务

1. 新建 `common/account/detection/report/ai/storage` 包目录
2. 移动公共配置与安全类
3. 移动账户相关类
4. 移动检测相关 Controller、Entity、Mapper、MQ、Consumer
5. 移动 AI、MinIO、报告相关类
6. 修复 import

### 验收

- `mvn -DskipTests compile` 通过

## Sprint 2：账户与检测主链路应用服务化

### 任务

1. 新增账户域 6 个 application service
2. 改造 `AuthorizeController`
3. 改造 `AccountController`
4. 新增 `DetectionTaskApplicationService`
5. 新增 `DetectionExecutionApplicationService`
6. 新增 `DetectionQueryApplicationService`
7. 改造 `DetectionController`
8. 改造 `DetectionTaskConsumer`
9. 改造 `DetectionRecordController`

### 验收

- 登录、注册、验证码、资料更新功能可用
- 提交检测任务可用
- 查询任务进度可用
- MQ 检测消费链路可用

## Sprint 3：交付与报告链路应用服务化

### 任务

1. 新增 `DetectionDeliveryApplicationService`
2. 拆分 ZIP 构建逻辑
3. 新增 `TaskSummaryApplicationService`
4. 拆分 PDF 渲染和 AI 分析逻辑

### 验收

- ZIP 生成可用
- 邮件通知可用
- PDF 生成可用

## Sprint 4：基础设施适配器化

### 任务

1. 抽 `TokenIssuer` 与 `TokenReader`
2. 抽 `VerificationCodeCache` 与 `LoginThrottleCache`
3. 抽 `MinioObjectStorage`
4. 抽 `DifyGateway` 与 `DoubaoGateway`
5. 抽 `PythonDetectionGateway`
6. 抽 `TaskProgressCache`

### 验收

- 业务层不再直接操作 JWT、MinIO SDK、Redis key、RestTemplate 三方细节

## Sprint 5：命名与模型治理

### 任务

1. request/response/domain/application dto 分层归位
2. 状态值枚举化
3. 类名语义化
4. 清理重复依赖和平台耦合实现

### 验收

- 新人可以按目录直接理解系统结构

## 回滚策略

每一阶段必须可以回滚，因此要求：

1. 每个 Sprint 独立提交
2. 每个大步骤不要跨多个业务域同时乱改
3. 移包和改逻辑分开提交

推荐提交顺序：

1. `重构(structure): 迁移包结构`
2. `重构(account): 拆账户应用服务`
3. `重构(detection): 抽检测应用服务`
4. `重构(report): 抽报告应用服务`
5. `重构(infra): 抽第三方适配器`

## 风险点

### 风险 1：移包后扫描路径失效

关注：

- `@MapperScan`
- `@ComponentScan`
- Spring Boot 自动扫描路径

### 风险 2：JSON / MQ 结构被无意修改

关注：

- `DetectionTaskMessage`
- `DetectionZipMessage`
- `DetectionMailMessage`

### 风险 3：Controller 参数绑定失效

关注：

- `@RequestBody`
- `@RequestParam`
- DTO / VO 包名调整

### 风险 4：配置类引用断裂

关注：

- `application.yml`
- `@ConfigurationProperties`
- `@Value`

### 风险 5：账户模块拆分不彻底

关注：

- 不能把 `AccountServiceImpl` 仅仅改名后继续保留为大而全服务
- 不能让验证码、Token、头像上传继续穿透到 Controller

## 最终验收标准

当本轮重构完成，至少应满足：

1. 代码目录按业务域可读
2. Controller 不再承担核心业务编排
3. MQ Consumer 不再承担状态机编排
4. 第三方系统调用都有明确 adapter / gateway
5. 检测、报告、AI、存储、账户的边界清晰
6. 账户相关能力统一收敛到单一 `account` 模块
7. 保持当前 API、数据库和 MQ 协议兼容

## 一句话结论

这次重构不是整理目录，而是重建系统边界。特别是账户相关能力，要彻底从“认证和资料维护混在一个大 Service 中”升级为“单一账户模块内分层清晰、职责可落地、类设计可执行”的结构。
