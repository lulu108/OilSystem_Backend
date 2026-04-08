# 存储模块文档

## 模块范围

`storage` 负责对象存储，不感知检测、报告、AI 的业务含义。

建议结构：

```text
storage/
  application/
  infrastructure/
```

## 当前实现方式

当前相关类：

- [MinioUploadController.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/controller/MinioUploadController.java)
- [MinioServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/MinioServiceImpl.java)
- [MinioConfig.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/config/MinioConfig.java)

## 原本的运作模式

```mermaid
flowchart LR
    A[Client] --> B[MinioUploadController]
    B --> C[MinioServiceImpl]
    C --> D[MinIO]
```

## 当前问题

- MinIO 逻辑散落在多个业务流程中直接调用
- 上传、下载、预签名 URL 逻辑与业务模块耦合
- MinIO 还没有被抽象成可替换的对象存储能力

## 重构后的职责划分

### `storage.application`

建议新增：

- `ObjectStorageApplicationService`
- `UploadPresignApplicationService`

职责：

- 提供统一的对象存储操作入口
- 提供预签名上传/下载能力

### `storage.infrastructure`

职责：

- MinIO SDK 封装
- 对象 URL 生成
- PUT / GET 预签名 URL 生成

## 重构后的运作方式

```mermaid
flowchart LR
    A[Business Module] --> B[storage.application]
    B --> C[MinioObjectStorage]
    C --> D[MinIO]
```

## 目标效果

- 检测、报告、AI、账户模块都通过统一存储接口访问 MinIO
- 将来如果要替换 OSS / S3，只需要改 `storage.infrastructure`
