# Report 模块说明

## 1. 模块定位与架构

`report` 模块负责检测任务总结与 PDF 报告能力。它不直接暴露独立 HTTP 接口，而是被 `detection` 模块在“任务总结/报告生成”场景中调用。

当前结构分为：

- `application`：组织任务总结生成流程
- `domain`：定义报告实体和报告仓储接口
- `infrastructure`：AI 分析、媒体处理、PDF 渲染、数据库落库
- `config`：总结参数与 PDF 配置

整体链路如下：

```text
detection / query service
  -> TaskSummaryApplicationService
  -> TaskSummaryGenerator / DefaultTaskSummaryGenerator
  -> TaskAiAnalysisService / VideoFrameExtractor / TaskPdfGenerator
  -> DetectTaskReportRepository
  -> MySQL + MinIO(间接) + AI 服务
```

## 2. 现有接口与功能

当前模块没有独立 Controller，对外主要通过应用服务提供能力：

- 任务总结文本生成
- 调用 AI 对任务结果进行分析
- 视频抽帧辅助总结
- 渲染 PDF 报告
- 报告信息写入 `detect_task_report`

在系统中的实际入口通常来自：

- `GET /api/detection/record/tasks/summary`

该接口底层会进一步联动 `report` 模块完成总结或报告生成。

## 3. 文件结构详细说明

```text
report
├─ application
│  ├─ DefaultTaskSummaryGenerator.java
│  ├─ TaskSummaryApplicationService.java
│  └─ TaskSummaryGenerator.java
├─ config
│  ├─ PdfProperties.java
│  └─ TaskSummaryProperties.java
├─ domain
│  ├─ model
│  │  └─ DetectTaskReport.java
│  └─ repository
│     └─ DetectTaskReportRepository.java
├─ infrastructure
│  ├─ gateway
│  │  ├─ TaskAiAnalysisService.java
│  │  └─ TaskAiAnalysisServiceImpl.java
│  ├─ media
│  │  ├─ FileDownloadUtil.java
│  │  ├─ SimpleMultipartFile.java
│  │  └─ VideoFrameExtractor.java
│  ├─ persistence
│  │  ├─ DetectTaskReportRepositoryImpl.java
│  │  └─ mapper
│  │     └─ DetectTaskReportMapper.java
│  └─ renderer
│     └─ TaskPdfGenerator.java
└─ docs
   └─ README.md
```

各目录职责说明：

- `application`：定义总结生成入口和默认实现
- `config`：管理 PDF 字体、抽帧间隔、AI Bot 名称等参数
- `domain/model`：报告表对应的领域对象
- `domain/repository`：报告持久化抽象
- `infrastructure/gateway`：连接 AI 总结分析服务
- `infrastructure/media`：下载媒体文件、构造临时文件、视频抽帧
- `infrastructure/persistence`：报告表读写
- `infrastructure/renderer`：把总结内容渲染成 PDF

## 4. 当前实现特点

- 该模块对 `detection` 模块存在明显依赖，属于下游支持模块
- 总结与 PDF 生成链路较长，依赖外部 AI、媒体处理和存储环境
- 如果后续继续重构，适合再拆成“总结生成”和“PDF 渲染”两个更清晰的能力单元
