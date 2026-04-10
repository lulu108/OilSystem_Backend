# AI 模块文档

## 模块范围

`ai` 模块负责通用 AI 对话能力，不负责检测执行和报告生成本身。

建议结构：

```text
ai/
  controller/
  application/
  infrastructure/
```

## 当前实现方式

当前相关代码：

- [DifyController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/DifyController.java)
- [DifyServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/DifyServiceImpl.java)
- [DifyClient.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/DifyClient.java)
- [DoubaoAIClient.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/DoubaoAIClient.java)
- [ChatHistory.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/ChatHistory.java)

## 原本的运作模式

```mermaid
flowchart LR
    A[Client] --> B[DifyController]
    B --> C[DifyServiceImpl]
    C --> D[DifyClient]
    C --> E[ChatHistoryMapper]
    B --> F[MinioService]
```

## 当前问题

- AI 对话能力和文件上传能力在入口层有耦合
- Dify / 豆包适配器仍然以工具类形式存在
- AI 模块的“对话业务编排”和“三方 AI 接入”没有分层

## 重构后的职责划分

### `ai.controller`

- 文本问答
- 图片问答

### `ai.application`

建议新增：

- `ChatApplicationService`

职责：

- 组织对话请求
- 落聊天记录
- 选择 AI Bot
- 统一处理流式返回

### `ai.infrastructure`

职责：

- Dify Gateway
- 豆包 Gateway
- ChatHistory Repository

## 重构后的运作方式

```mermaid
flowchart LR
    A[Client] --> B[ai.controller]
    B --> C[ChatApplicationService]
    C --> D[DifyGateway / DoubaoGateway]
    C --> E[(ChatHistory Repository)]
    C --> F[storage.application]
```

## 目标效果

- AI 模块成为独立的通用能力模块
- 对话能力可以被检测总结、知识问答、未来助手功能复用
- AI 接入渠道替换成本更低
