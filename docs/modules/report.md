# 报告模块文档

## 模块范围

`report` 负责检测结果总结和报告输出，不负责检测执行本身。

建议结构：

```text
report/
  controller/
  application/
  domain/
  infrastructure/
```

## 当前实现方式

当前核心类：

- [DefaultTaskSummaryGenerator.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/report/application/DefaultTaskSummaryGenerator.java)
- [TaskAiAnalysisServiceImpl.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/service/impl/TaskAiAnalysisServiceImpl.java)
- [TaskPdfGenerator.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/TaskPdfGenerator.java)
- [VideoFrameExtractor.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/utils/VideoFrameExtractor.java)
- [DetectTaskReport.java](D:/codeProjects/ModelEngine-Groupnexent/DDT_Backend/src/main/java/com/backend/entity/DetectTaskReport.java)

## 原本的运作模式

```mermaid
flowchart LR
    A[DetectionRecordController] --> B[DefaultTaskSummaryGenerator]
    B --> C[DetectTaskMapper]
    B --> D[DetectFileRecordMapper]
    B --> E[TaskAiAnalysisServiceImpl]
    B --> F[TaskPdfGenerator]
    B --> G[VideoFrameExtractor]
    B --> H[MinIO]
    B --> I[DetectTaskReportMapper]
```

## 当前问题

- `DefaultTaskSummaryGenerator` 是当前报告生成主流程类
- 查询、媒体处理、AI 分析、Markdown 拼接、PDF 生成、上传全部堆在一个类里
- 报告能力和检测能力交叉过深

## 重构后的职责划分

### `report.application`

建议新增：

- `TaskSummaryApplicationService`
- `TaskSummaryAssembler`

职责：

- 汇总任务数据
- 编排 AI 分析
- 编排 PDF 生成
- 编排存储上传

### `report.domain`

职责：

- 报告实体
- 报告状态模型
- 报告生成规则

### `report.infrastructure`

职责：

- PDF 渲染器
- 视频帧提取器
- 文件下载器
- 报告持久化
- 对 AI 和 Storage 的适配调用

## 重构后的运作方式

```mermaid
flowchart TB
    controller[Report Entry / DetectionRecordController] --> app[TaskSummaryApplicationService]
    app --> assembler[TaskSummaryAssembler]
    assembler --> taskRepo[(DetectTask Repository)]
    assembler --> fileRepo[(DetectFileRecord Repository)]
    assembler --> reportRepo[(DetectTaskReport Repository)]

    app --> analysis[TaskAnalysisGateway]
    app --> renderer[TaskReportPdfRenderer]
    app --> media[VideoFrameExtractor]
    app --> downloader[FileDownloadAdapter]
    app --> storage[storage.application]
```

## 目标效果

- 报告生成链路从检测链路中相对独立出来
- 报告模块只负责“总结和输出”
- 后续新增 Word 报告、HTML 报告、报告模板时，有明确位置扩展
