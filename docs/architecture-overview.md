# 总体架构文档

## 文档目的

本文档用于统一说明当前仓库的核心功能模块、原始实现方式、当前运作模式，以及重构目标下的目录结构、职责划分、模块调度方式和总体架构图。

配套模块文档：

- [common-and-security.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/common-and-security.md)
- [auth-and-account.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/auth-and-account.md)
- [detection.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/detection.md)
- [report.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/report.md)
- [ai.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/ai.md)
- [storage.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/storage.md)

## 1. 核心功能模块

当前项目的核心能力收敛为 5 个业务模块和 1 个公共支撑层：

1. `common`
   提供全局配置、安全、统一响应、异常处理和通用基础工具
2. `account`
   统一负责登录、注册、验证码、密码重置、Token 协作、头像上传、密码修改、账户资料维护
3. `detection`
   负责检测任务提交、执行、结果查询、批量打包与通知
4. `report`
   负责检测总结、AI 分析、PDF 生成、报告记录
5. `ai`
   负责 Dify / 豆包等 AI 对话能力与聊天记录管理
6. `storage`
   负责 MinIO 上传、下载、预签名 URL 和对象存储抽象

## 2. 原本的实现方式

当前仓库是单体 Spring Boot 项目，主代码集中在：

- [src/main/java/com/backend](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend)

原始结构按技术层平铺：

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

### 这种实现方式的特点

- 所有业务共享同一套 `controller/service/mapper/utils`
- 新功能通常直接追加到现有技术层目录
- Controller 和 MQ Consumer 中包含较多业务编排逻辑
- `service` 和 `utils` 的职责边界不清晰
- 账户认证和资料维护围绕同一张账户表展开，但没有形成统一业务模块

### 这种实现方式的实际运作模式

1. 前端请求进入 Controller
2. Controller 直接调用 Service，部分场景还会直接碰 Redis、Mapper、MQ
3. Service 既承担业务编排，又承担第三方系统集成
4. MQ Consumer 收到消息后直接推进任务状态、写库、发后续消息

这会导致：

- Controller 很重
- Consumer 很重
- Service 成为无边界的“大类”
- 很难回答“哪个类才是业务调度中枢”

## 3. 当前运作模式

### 3.1 HTTP 主链路

```mermaid
flowchart LR
    A[Frontend / Client] --> B[Controller]
    B --> C[Service]
    B --> D[Mapper / Redis / MQ]
    C --> E[(MySQL)]
    C --> F[MinIO / Dify / Python Service]
    D --> E
```

### 3.2 MQ 主链路

```mermaid
flowchart LR
    A[DetectionController] --> B[RabbitMQ]
    B --> C[DetectionTaskConsumer]
    C --> D[Python Detection Service]
    C --> E[MySQL]
    C --> F[Redis]
    C --> G[Trigger ZIP Message]
    G --> H[DetectionZipConsumer]
    H --> I[MinIO]
    H --> J[MailQueueListener]
```

### 当前问题总结

1. 调度分散
   核心业务调度逻辑散落在 Controller、Service、Consumer
2. 边界模糊
   业务能力没有按模块聚合
3. 难以扩展
   一处需求改动容易牵动多层实现
4. 难以重构
   未来想做多模块或服务拆分时，没有稳定边界

## 4. 重构目标

重构后的项目仍然保持单体应用，但要变成“单体内按业务域分层”。

目标目录结构：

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
    domain/
    infrastructure/

  detection/
    controller/
    application/
    domain/
    infrastructure/
    mq/

  report/
    controller/
    application/
    domain/
    infrastructure/

  ai/
    controller/
    application/
    infrastructure/

  storage/
    application/
    infrastructure/
```

## 5. 重构后的职责划分

### `controller`

- 负责接收 HTTP 请求
- 负责基础参数校验
- 负责调用 `application`
- 不承担核心业务调度

### `application`

- 负责核心业务编排
- 负责跨领域对象和基础设施能力的流程调度
- 是模块内部的真正中枢

### `domain`

- 负责业务对象、状态和规则
- 不直接依赖 HTTP、MQ、Redis、MinIO、Dify 等技术实现

### `infrastructure`

- 负责数据库访问
- 负责第三方系统接入
- 负责 Redis、MQ、MinIO、Dify、Python 服务等技术适配

### `mq`

- 放消息体和消息消费者入口
- Consumer 只做消息入口适配
- 核心流程仍交由 `application` 调度

## 6. 重构后的整体运作方式

### 6.1 HTTP 调度方式

```mermaid
flowchart LR
    A[Client] --> B[Controller]
    B --> C[Application Service]
    C --> D[Domain Model / Domain Rule]
    C --> E[Repository / Mapper]
    C --> F[Infrastructure Gateway]
    E --> G[(MySQL)]
    F --> H[(Redis)]
    F --> I[RabbitMQ]
    F --> J[MinIO]
    F --> K[Dify / Doubao / Python]
```

### 6.2 MQ 调度方式

```mermaid
flowchart LR
    A[RabbitMQ] --> B[Consumer]
    B --> C[Application Service]
    C --> D[Domain]
    C --> E[Repository]
    C --> F[Gateway / Cache / Storage]
```

### 6.3 核心原则

1. Controller 不做调度
2. Consumer 不做调度
3. `application` 负责调度
4. `domain` 负责规则
5. `infrastructure` 负责技术接入

## 7. 总体模块关系图

```mermaid
flowchart TB
    client[Client / Frontend]

    subgraph app[Spring Boot Monolith]
        common[common]
        account[account]
        detection[detection]
        report[report]
        ai[ai]
        storage[storage]
    end

    mysql[(MySQL)]
    redis[(Redis)]
    rabbit[(RabbitMQ)]
    minio[(MinIO)]
    py[Python Detection Service]
    dify[Dify / Doubao]
    mail[Mail Server]

    client --> account
    client --> detection
    client --> ai
    client --> storage

    account --> common
    detection --> common
    report --> common
    ai --> common
    storage --> common

    account --> mysql
    account --> redis
    account --> storage

    detection --> mysql
    detection --> redis
    detection --> rabbit
    detection --> py
    detection --> storage

    report --> mysql
    report --> storage
    report --> dify

    ai --> mysql
    ai --> dify
    ai --> storage

    storage --> minio
    detection --> mail
```

## 8. 推荐阅读顺序

如果要理解全项目，建议按下面顺序阅读：

1. [common-and-security.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/common-and-security.md)
2. [auth-and-account.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/auth-and-account.md)
3. [storage.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/storage.md)
4. [detection.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/detection.md)
5. [report.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/report.md)
6. [ai.md](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/docs/modules/ai.md)

## 9. 结论

这次重构目标不是简单改目录，而是把核心业务调度收敛到各模块的 `application` 层，让每个模块按职责协作，而不是继续在 `controller/service/utils/listen` 之间无边界扩散。

其中账户相关能力不再拆成 `auth` 与 `account` 两个模块，而是统一收敛到单一 `account` 模块中，后续所有登录、注册、资料维护、安全协作都以这个模块为重构边界。
