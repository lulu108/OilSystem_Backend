# AI 模块说明

## 1. 模块定位与架构

`ai` 模块负责 AI 对话能力接入，当前重点是 Dify SSE 流式对话，同时保留豆包客户端能力与聊天记录持久化。

当前模块结构为：

- `controller`：暴露 AI 对话 HTTP 接口
- `application`：编排对话流程、SSE 推送、聊天记录写入
- `domain`：定义聊天记录模型与仓储接口
- `infrastructure`：对接 Dify、豆包和数据库
- `config`：维护 AI 相关 Provider 与 Bot 配置

整体调用链路如下：

```text
HTTP Request
  -> DifyController
  -> ChatApplicationService
  -> DifyClient / DoubaoAIClient
  -> ChatHistoryRepository
  -> 外部 AI 服务 + MySQL
```

## 2. 现有接口与功能

- `POST /dify/chat/stream`
  - 功能：文本流式问答
  - 输入：`query`、`bot`、可选 `accountId`
  - 返回：`SseEmitter`
  - 底层逻辑：`DifyController` -> `ChatApplicationService.streamChat(...)` -> `DifyClient`

- `POST /dify/chat/image/stream`
  - 功能：携带图片的流式问答
  - 输入：`query`、`bot`、`image`、可选 `accountId`
  - 返回：`SseEmitter`
  - 底层逻辑：`DifyController` -> `ChatApplicationService.streamChatWithImage(...)` -> `DifyClient`

模块内部还包含以下非 HTTP 功能：

- 聊天历史持久化到 `chat_history`
- 豆包客户端封装，作为可切换 AI Provider
- 不同 Bot 的 URL / API Key 配置管理

## 3. 文件结构详细说明

```text
ai
├─ application
│  └─ ChatApplicationService.java
├─ config
│  ├─ AIConfig.java
│  └─ DifyConfig.java
├─ controller
│  └─ DifyController.java
├─ domain
│  ├─ model
│  │  └─ ChatHistory.java
│  └─ repository
│     └─ ChatHistoryRepository.java
├─ infrastructure
│  ├─ dify
│  │  └─ DifyClient.java
│  ├─ doubao
│  │  └─ DoubaoAIClient.java
│  └─ persistence
│     ├─ ChatHistoryRepositoryImpl.java
│     └─ mapper
│        └─ ChatHistoryMapper.java
└─ docs
   └─ README.md
```

各目录职责说明：

- `application`：处理 SSE 生命周期、对话编排、消息落库
- `config`：封装 `ai.*` 与 `dify.*` 配置结构
- `controller`：只负责把 HTTP 请求转换成应用服务调用
- `domain/model`：聊天记录领域对象
- `domain/repository`：聊天历史读写抽象
- `infrastructure/dify`：Dify API 客户端
- `infrastructure/doubao`：豆包 API 客户端
- `infrastructure/persistence`：聊天历史仓储实现

## 4. 当前实现特点

- 当前对外 Controller 名称仍叫 `DifyController`，说明主运行路径仍偏向 Dify
- 豆包客户端已经存在，但是否完整进入主调用链取决于运行配置
- AI 能力强依赖外部服务可用性，模块本身主要负责适配、转发、流式输出和历史记录存储
