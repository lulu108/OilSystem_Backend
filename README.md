# DDT Backend

DDT Backend 是一个基于 Spring Boot 3 的后端服务，当前承载了账号认证、AI 对话、检测任务提交与结果查询、批量检测打包、任务总结 PDF 生成，以及 MinIO 文件上传等能力。

## 技术栈

- Java 17
- Spring Boot 3.5
- Spring Web
- Spring Security + JWT
- MyBatis / MyBatis-Plus
- MySQL
- Redis
- RabbitMQ
- MinIO
- Knife4j / OpenAPI
- Dify / 豆包 AI 接入
- iText PDF / OpenHTMLToPDF
- JavaCV / JCodec

## 核心能力

- 用户注册、登录、邮箱验证码、密码重置
- JWT 鉴权与用户资料维护
- MinIO 预签名上传 URL 生成
- 检测任务提交、进度查询、结果查询
- 批量检测结果压缩打包并邮件通知
- Dify 文本/图像对话流式输出
- 检测任务 AI 总结与 PDF 报告生成

## 目录概览

```text
src/main/java/com/backend
  config/        Spring 与基础设施配置
  controller/    HTTP 接口
  entity/        实体、DTO、VO
  filter/        JWT/CORS 过滤器
  listen/        RabbitMQ 消费者
  mapper/        MyBatis / MyBatis-Plus Mapper
  mq/            MQ 消息体
  service/       业务服务接口与实现
  utils/         工具类与第三方封装

src/main/resources
  application.yml
  fonts/

docs/
  current-architecture.md
  refactor-plan.md
```

## 运行前准备

项目运行依赖以下外部服务：

- MySQL
- Redis
- RabbitMQ
- MinIO
- Dify Bot 配置
- 可选：Neo4j
- 可选：检测 Python 服务

`src/main/resources/application.yml` 中大部分配置通过环境变量注入，至少需要准备以下变量：

```text
DB_HOST
DB_PORT
DB_NAME
DB_USERNAME
DB_PASSWORD

REDIS_HOST
REDIS_PORT
REDIS_PASSWORD

RABBITMQ_HOST
RABBITMQ_PORT
RABBITMQ_USERNAME
RABBITMQ_PASSWORD

MINIO_ENDPOINT
MINIO_ACCESS_KEY
MINIO_SECRET_KEY
MINIO_BUCKET_NAME

JWT_KEY
JWT_EXPIRE

MAIL_HOST
MAIL_USERNAME
MAIL_PASSWORD

DETECT_PYTHON_RGB_URL
DETECT_PYTHON_FUSION_URL

AI_PROVIDER
DOUBAO_API_KEY
DOUBAO_API_URL

DIFY_QUERYBOT_URL
DIFY_QUERYBOT_API_KEY
DIFY_GRAPHRAG_URL
DIFY_GRAPHRAG_API_KEY
DIFY_TASKSUMMARY_URL
DIFY_TASKSUMMARY_API_KEY
```

可选配置：

```text
NEO4J_URI
NEO4J_USERNAME
NEO4J_PASSWORD
NEO4J_DATABASE

PDF_FONT_PATH
PDF_FONT_FAMILY
SUMMARY_VIDEO_FRAME_INTERVAL_SECONDS
DETECT_BATCH_MAX
DETECT_ZIP_PREFIX
```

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

只运行任务总结 PDF 测试：

```bash
./mvnw -Dtest=TaskPdfGeneratorTest test
```

## 接口入口

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Knife4j: `http://localhost:8080/doc.html`

认证相关接口：

- `POST /auth/login`
- `GET /auth/askcode`
- `POST /auth/register`
- `POST /auth/reset_password`

检测相关接口：

- `POST /api/detection/submit`
- `GET /api/detection/result/{batchId}`
- `GET /api/detection/record/all`
- `GET /api/detection/record/allTasks`
- `GET /api/detection/record/files`
- `GET /api/detection/record/tasks/summary`

文件与 AI 接口：

- `POST /api/minio/presigned-put`
- `POST /dify/chat/stream`
- `POST /dify/chat/image/stream`

## 当前架构说明

当前仓库已经具备完整业务能力，但仍然是单模块、按技术层平铺组织。继续增加业务时，控制器、服务、工具类和基础设施代码会持续耦合。

更详细的结构分析见：

- [architecture-overview.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/architecture-overview.md)
- [current-architecture.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/current-architecture.md)
- [refactor-plan.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/refactor-plan.md)

模块级文档见：

- [common-and-security.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/common-and-security.md)
- [auth-and-account.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/auth-and-account.md)
- [detection.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/detection.md)
- [report.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/report.md)
- [ai.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/ai.md)
- [storage.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/storage.md)

## 已知问题

- `pom.xml` 中存在重复依赖与平台绑定依赖，后续需要清理
- 当前包结构按技术层平铺，不利于按业务域扩展
- MQ、MinIO、AI、PDF、检测流程耦合在同一应用模块中
- README 之外的部分项目说明仍散落在 `prompt/`、`.ai/` 等目录
