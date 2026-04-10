# DDT Backend

DDT Backend 是一个基于 Spring Boot 3 的后端服务，当前代码已经按业务域拆分为 `account`、`ai`、`common`、`detection`、`report`、`storage` 六个模块。项目主要承载账户认证、检测任务处理、AI 对话、对象存储接入，以及检测报告生成能力。

## 技术栈

- Java 17
- Spring Boot 3.5
- Spring Web
- Spring Security + JWT
- MyBatis / MyBatis-Plus / PageHelper
- MySQL
- Redis
- RabbitMQ
- MinIO
- Knife4j / OpenAPI
- Dify / 豆包 AI 接入
- iText PDF / OpenHTMLToPDF
- JavaCV / JCodec
- Neo4j Java Driver

## 当前代码结构

```text
src/main/java/com/backend
  DdtBackendApplication.java
  account/
    application/
    controller/
    domain/
    infrastructure/
  ai/
    application/
    config/
    controller/
    domain/
    infrastructure/
  common/
    config/
    response/
    security/
    util/
  detection/
    application/
    config/
    controller/
    domain/
    infrastructure/
    mq/
  report/
    application/
    config/
    domain/
    infrastructure/
  storage/
    application/
    config/
    controller/
    infrastructure/
```

### 模块职责

- `account`：登录、注册、验证码、密码重置、账户资料、头像上传、密码修改。
- `ai`：Dify / 豆包对话接入、聊天记录持久化。
- `common`：全局配置、安全过滤器、统一响应、通用工具。
- `detection`：检测任务提交、进度查询、结果查询、异步消费、邮件通知、Python 检测调用。
- `report`：任务总结、AI 分析、PDF 渲染与报告落库。
- `storage`：MinIO 上传、预签名 URL、对象存储封装。

## 文档索引

- [总体架构](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/architecture-overview.md)
- [当前架构分析](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/current-architecture.md)
- [重构方案](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/refactor-plan.md)
- [公共与安全模块](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/common-and-security.md)
- [账户模块](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/auth-and-account.md)
- [检测模块](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/detection.md)
- [报告模块](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/report.md)
- [AI 模块](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/ai.md)
- [存储模块](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/storage.md)

## 配置方式

当前项目直接从 [application.yml](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/resources/application.yml) 读取配置，不再依赖环境变量。你现在维护的是单一主配置文件，启动前需要确认以下外部服务地址和凭证可用：

- `spring.datasource`：MySQL
- `spring.data.redis`：Redis
- `spring.rabbitmq`：RabbitMQ
- `spring.mail`：SMTP 邮件服务
- `minio`：MinIO
- `detect.python`：Python 检测服务
- `ai.doubao`：豆包接口
- `dify.bots`：Dify Bot 地址与 Key
- `neo4j`：Neo4j 图数据库
- `summary` / `pdf`：报告生成相关参数

## 外部依赖

项目运行依赖以下外部服务：

- MySQL
- Redis
- RabbitMQ
- MinIO
- SMTP 邮件服务
- Python 检测服务
- Dify 或豆包 AI 服务
- 可选：Neo4j

其中：

- `MySQL`、`Redis`、`RabbitMQ`、`MinIO` 是后端运行的基础依赖。
- `Python 检测服务` 只影响检测任务执行链路。
- `Dify / 豆包` 只影响 AI 对话和任务总结能力。
- `Neo4j` 当前属于扩展依赖，不是所有接口的硬前置条件。

## 启动方式

### 1. 使用 Maven Wrapper

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

### 2. 打包后启动

```bash
./mvnw clean package -DskipTests
java -jar target/DDT_backend-0.0.1-SNAPSHOT.jar
```

## 测试

运行全部测试：

```bash
./mvnw test
```

只运行 PDF 相关测试：

```bash
./mvnw -Dtest=TaskPdfGeneratorTest test
```

注意：当前测试并不完全隔离外部依赖，RabbitMQ 等服务未启动时，集成测试可能失败或阻塞。

## 主要接口

### 账户模块

- `GET /auth/askcode`
- `POST /auth/register`
- `POST /auth/reset_password`
- `POST /auth/login`
- `POST /account/updatePassword`
- `POST /account/uploadAvatar`

### 检测模块

- `POST /api/detection/submit`
- `GET /api/detection/result/{batchId}`
- `GET /api/detection/record/all`
- `GET /api/detection/record/allTasks`
- `GET /api/detection/record/files`
- `GET /api/detection/record/tasks/summary`

### 存储与 AI 模块

- `POST /api/minio/presigned-put`
- `POST /dify/chat/stream`
- `POST /dify/chat/image/stream`

## 文档入口

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Knife4j: `http://localhost:8080/doc.html`

## 当前状态说明

当前仓库已经完成第一轮按业务域拆分，但依然处于重构中段：

- 目录结构已从旧的技术层平铺转向模块化。
- 外部依赖仍然较多，测试隔离不完整。
- 文档已拆分到 `docs/` 和各模块说明文件，但仍需要持续同步代码演进。
- `pom.xml` 中还存在后续可清理项，例如平台绑定依赖与重复能力。
