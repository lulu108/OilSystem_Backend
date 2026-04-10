# Storage 模块说明

## 1. 模块定位与架构

`storage` 模块负责对象存储访问，当前核心实现为 MinIO。它向其他模块提供统一的上传与预签名 URL 能力，被头像上传、检测文件上传、报告归档等场景复用。

当前结构为：

- `controller`：暴露预签名上传接口
- `application`：封装对象存储业务能力
- `infrastructure`：对接 MinIO SDK
- `config`：初始化 MinIO 客户端配置
- `application/dto`：定义上传请求与响应结构

整体链路如下：

```text
HTTP Request / Other Module
  -> UploadPresignApplicationService / ObjectStorageApplicationService
  -> MinioService
  -> MinioServiceImpl
  -> MinIO
```

## 2. 现有接口与功能

- `POST /api/minio/presigned-put`
  - 功能：批量生成 MinIO 预签名上传地址与访问地址
  - 输入：上传对象列表、目录、文件名等信息
  - 输出：每个对象对应的 `putUrl`、`getUrl`、`objectKey`
  - 底层逻辑：`MinioUploadController` -> `UploadPresignApplicationService` -> `MinioServiceImpl`

模块内部还承担以下能力：

- 直接上传图片
- 直接上传通用文件
- 生成对象公开/签名访问 URL
- 封装对象名、Bucket、路径前缀等存储细节

## 3. 文件结构详细说明

```text
storage
├─ application
│  ├─ ObjectStorageApplicationService.java
│  ├─ UploadPresignApplicationService.java
│  └─ dto
│     ├─ UploadPresignItemRequest.java
│     ├─ UploadPresignItemResponse.java
│     └─ UploadPresignRequest.java
├─ config
│  └─ MinioConfig.java
├─ controller
│  └─ MinioUploadController.java
├─ infrastructure
│  └─ minio
│     ├─ MinioService.java
│     └─ MinioServiceImpl.java
└─ docs
   └─ README.md
```

各目录职责说明：

- `application`：对上层隐藏 MinIO SDK 细节
- `application/dto`：定义预签名上传场景下的数据结构
- `config`：创建 MinIO 客户端与配置 Bean
- `controller`：对前端提供预签名接口
- `infrastructure/minio`：真正执行上传、签名、对象访问等操作

## 4. 当前实现特点

- 该模块已经形成较清晰的基础设施服务边界
- `account`、`detection`、`report` 都会通过它间接使用对象存储
- 后续如果接入其他对象存储实现，这个模块适合继续抽象成更标准的 `ObjectStorageProvider`
