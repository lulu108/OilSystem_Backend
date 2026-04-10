# 当前仓库架构说明

## 概述

当前仓库是一个单体 Spring Boot 后端项目，代码入口为 [DdtBackendApplication.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/DdtBackendApplication.java)。项目采用“单模块 + 按技术层分包”的组织方式，所有业务能力集中在 `src/main/java/com/backend` 下。

这套结构在项目早期推进很快，但随着检测、AI、对象存储、消息队列、PDF 生成等能力持续叠加，业务边界已经开始互相渗透。

## 技术栈

基础框架：

- Spring Boot 3.5
- Spring MVC
- Spring Security
- Spring AMQP
- Spring Data Redis

数据与存储：

- MySQL
- MyBatis
- MyBatis-Plus
- Redis
- MinIO
- Neo4j

AI 与媒体处理：

- Dify Bot
- 豆包 AI
- JavaCV
- JCodec
- iText PDF
- OpenHTMLToPDF

文档与接口：

- OpenAPI 3
- Knife4j

## 当前目录分层

### `config`

基础设施与框架配置集中在 `config` 包，包括：

- 安全配置：[SecurityConfiguration.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/SecurityConfiguration.java)
- MQ 配置：`RabbitConfiguration`、`DetectionRabbitConfig`
- 存储与外部系统配置：`MinioConfig`、`DifyConfig`、`AIConfig`、`Neo4jConfig`
- 其他通用配置：`RestTemplateConfig`、`AsyncConfig`、`WebConfiguration`

问题：

- 业务相关配置和基础框架配置混在一起
- 检测、AI、PDF、MQ 的配置没有形成按业务域聚合

### `controller`

控制器承担了主要 HTTP 入口：

- [AuthorizeController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AuthorizeController.java)
  负责注册、验证码、密码重置
- [AccountController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AccountController.java)
  负责密码修改、头像上传
- [DetectionController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionController.java)
  负责检测任务提交、任务进度查询
- [DetectionRecordController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionRecordController.java)
  负责检测记录、文件记录、任务总结查询
- [DifyController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DifyController.java)
  负责 AI 对话流式接口
- [MinioUploadController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/MinioUploadController.java)
  负责 MinIO 预签名上传

问题：

- 部分控制器直接依赖 Mapper 或基础设施组件，而不是完整业务服务
- 检测控制器同时关心任务创建、Redis 计数键、MQ 消息组装

### `service`

服务层已经存在，但边界还不稳定：

- [AccountServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/AccountServiceImpl.java)
  覆盖注册、验证码、密码重置、头像上传、`UserDetailsService`
- [DetectionRecordServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/DetectionRecordServiceImpl.java)
  负责检测记录查询和总结入口
- [DifyServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/DifyServiceImpl.java)
  负责 Dify 流式对话与聊天记录落库
- [MinioServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/MinioServiceImpl.java)
  负责对象存储与预签名 URL
- [DefaultTaskSummaryGenerator.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/report/application/DefaultTaskSummaryGenerator.java)
  负责汇总任务、调用 AI、生成 PDF、上传结果
- `TaskAiAnalysisServiceImpl`
  负责 AI 总结分析

问题：

- Service 有些是“纯业务服务”，有些是“第三方封装”，职责类型不统一
- 检测任务主流程没有独立应用服务，导致逻辑散落在 Controller、MQ Consumer、Mapper 中

### `listen`

MQ 消费集中在 `listen` 包：

- [DetectionTaskConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionTaskConsumer.java)
  负责消费检测任务、调用 Python 服务、回写结果、更新任务状态
- [DetectionZipConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionZipConsumer.java)
  负责构建 ZIP 包、上传 MinIO、发送邮件消息
- `MailQueueListener`
  负责邮件发送

问题：

- Consumer 中包含明显业务编排逻辑
- MQ 消费者已经不仅是“接收消息”，还承担了状态机推进

### `mapper` / `entity`

持久化层使用 MyBatis 与 MyBatis-Plus，核心实体包括：

- `Account`
- `DetectTask`
- `DetectFileRecord`
- `DetectTaskReport`
- `ChatHistory`

问题：

- DTO、VO、Entity 都放在同一个大目录中
- 没有按业务域聚合，理解成本偏高

### `utils`

工具类数量较多，包括：

- `JwtUtils`
- `DifyClient`
- `DoubaoAIClient`
- `TaskPdfGenerator`
- `VideoFrameExtractor`
- `FileDownloadUtil`

问题：

- 工具类里有一部分其实已经是“领域基础设施”
- 目前没有明确区分 util、client、adapter、assembler

## 当前功能拆解

### 1. 账号与认证

实现位置：

- [AuthorizeController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AuthorizeController.java)
- [AccountController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/AccountController.java)
- [SecurityConfiguration.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/SecurityConfiguration.java)
- [AccountServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/AccountServiceImpl.java)

能力：

- 登录
- 注册
- 邮箱验证码发送
- 密码重置
- JWT 签发与校验
- 头像上传

### 2. 检测任务流

实现位置：

- [DetectionController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionController.java)
- [DetectionTaskConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionTaskConsumer.java)
- [DetectionZipConsumer.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/listen/DetectionZipConsumer.java)

能力：

- 提交单文件或批量检测任务
- 记录任务与文件记录
- 调用 Python 检测服务
- 更新任务状态、进度与结果
- 批量任务结果打包成 ZIP
- 批量任务邮件通知

### 3. 检测记录与报告

实现位置：

- [DetectionRecordController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DetectionRecordController.java)
- [DetectionRecordServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/DetectionRecordServiceImpl.java)
- [DefaultTaskSummaryGenerator.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/report/application/DefaultTaskSummaryGenerator.java)

能力：

- 分页查询用户任务
- 查询全部任务
- 查询任务文件列表
- 生成任务 AI 总结
- 生成 PDF 报告并上传 MinIO

### 4. AI 对话

实现位置：

- [DifyController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DifyController.java)
- [DifyServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/DifyServiceImpl.java)

能力：

- 文本问答 SSE 流式返回
- 图片问答 SSE 流式返回
- 聊天记录落库

### 5. 文件上传

实现位置：

- [MinioUploadController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/MinioUploadController.java)
- [MinioServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/MinioServiceImpl.java)

能力：

- 生成 MinIO PUT 预签名 URL
- 生成 MinIO GET URL
- 上传头像、报告、ZIP、媒体文件

## 当前构建方式的问题

最核心的问题不是“代码能不能跑”，而是“代码如何继续演进”。

当前结构的主要风险：

- 所有业务共享一个应用模块，变更影响面越来越大
- 技术层分包掩盖了业务边界，阅读入口不自然
- 检测链路跨 Controller、MQ、Mapper、Redis、MinIO，问题定位成本高
- AI、存储、PDF、媒体处理都在同一个模块内，测试与替换困难
- 很多类名在描述“技术实现”，而不是“业务职责”

这也是下一步必须推进重构的原因，详见：

- [refactor-plan.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/refactor-plan.md)
