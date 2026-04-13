package com.backend;

import com.backend.report.config.PdfProperties;
import com.backend.report.infrastructure.renderer.TaskPdfGenerator;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TaskPdfGeneratorTest {

    @Test
    void generatesPdfFromMarkdown() {
        PdfProperties properties = new PdfProperties();
        properties.setFontFamily("Source Han Sans SC");
        TaskPdfGenerator generator = new TaskPdfGenerator(properties);
        byte[] pdf = generator.generatePdf("# 测试\n\n这是PDF生成测试。\n");
        Assertions.assertNotNull(pdf);
        Assertions.assertTrue(pdf.length > 100);
    }

    @Test
    void generatesPdfFromComplexMarkdownWithLatexTablesAndCode() {
        PdfProperties properties = new PdfProperties();
        properties.setFontFamily("Source Han Sans SC");
        TaskPdfGenerator generator = new TaskPdfGenerator(properties);

        String markdown = complexMarkdown();

        byte[] pdf = generator.generatePdf(markdown);
        Assertions.assertNotNull(pdf);
        Assertions.assertTrue(pdf.length > 100);
    }

    @Test
    void writesComplexMarkdownPdfForManualInspection() throws IOException {
        PdfProperties properties = new PdfProperties();
        properties.setFontFamily("Source Han Sans SC");
        TaskPdfGenerator generator = new TaskPdfGenerator(properties);

        byte[] pdf = generator.generatePdf(complexMarkdown());
        Path output = Path.of("target", "manual-check", "report-render-sample.pdf");
        Files.createDirectories(output.getParent());
        Files.write(output, pdf);

        Assertions.assertTrue(Files.exists(output));
        Assertions.assertTrue(Files.size(output) > 100);
    }

    @Test
    void extractsReadableChineseTextFromGeneratedPdf() throws IOException {
        PdfProperties properties = new PdfProperties();
        properties.setFontFamily("Source Han Sans SC");
        TaskPdfGenerator generator = new TaskPdfGenerator(properties);

        byte[] pdf = generator.generatePdf(complexMarkdown());

        try (PDDocument document = PDDocument.load(pdf)) {
            String text = new PDFTextStripper().getText(document);
            Assertions.assertTrue(text.contains("城市交通巡检日报"));
            Assertions.assertTrue(text.contains("物流园区"));
            Assertions.assertTrue(text.contains("freight_car"));
        }
    }

    private String complexMarkdown() {
        return """
                # 城市交通巡检日报

                > 本文档用于模拟 AI 生成的复杂 Markdown 输出，覆盖常见排版元素与公式场景。

                2026 年 4 月 13 日 09:30 至 11:00，对东城区、物流园区和高架桥下匝道进行了三组巡检。整体来看，早高峰结束后主干道拥堵明显回落，但物流园区货运车辆聚集仍然显著，建议继续保留分时段限流策略。

                ---

                ## 1. 总体结论

                本次巡检的总体判断如下：

                - 主干道社会车辆占比高，主要集中在中部和右侧车道。
                - 物流园区的 `freight_car` 与 `truck` 数量明显高于其他区域。
                - 高架匝道口在短时间内出现了排队堆积，但持续时间较短。
                - 夜间模型迁移到白天场景后，误检率下降，置信度均值提升。

                若以检测稳定性作为评价指标，可使用行内公式 \\(score = \\frac{tp}{tp + fp}\\)；若以综合质量评价，可用：

                $$
                F_1 = \\frac{2PR}{P + R}
                $$

                裸公式行也需要正常渲染：
                density = \\frac{N}{A}
                risk = \\alpha \\cdot flow + \\beta \\cdot density

                ## 2. 分场景描述

                ### 2.1 东城区主干道

                东城区主干道样本中，小型社会车辆仍占主体，车流呈现由左向右逐步分散的特征。靠近十字路口的区域出现了短时堆积，但持续时间不长。

                重点观察：

                1. 路口等待区车辆以 `car` 为主。
                2. 中部区域存在少量 `bus` 与 `van`。
                3. 右侧辅路车速恢复较快，车辆密度低于中部主车道。

                ### 2.2 物流园区

                物流园区的典型问题不是拥堵，而是高密度集聚与车型结构单一。该区域的重型车占比较高，容易导致转弯半径不足和掉头效率下降。

                > 当 `freight_car` 的数量持续高于阈值时，建议额外关注装卸口与地磅入口位置。

                ### 2.3 高架匝道

                高架匝道的特点是峰值集中且衰减快。虽然总量不一定最大，但局部瞬时排队长度会显著拉高。

                ## 3. 数据摘要

                | 场景 | car | bus | van | freight_car | truck | 备注 |
                | --- | ---: | ---: | ---: | ---: | ---: | --- |
                | 东城区主干道 | 26 | 3 | 4 | 1 | 0 | 中部车道最拥挤 |
                | 物流园区 | 8 | 0 | 2 | 11 | 7 | 装卸区密集 |
                | 高架匝道 | 14 | 1 | 1 | 2 | 1 | 存在短时排队 |

                进一步统计时，车辆总数可以表示为：

                $$
                N = \\sum_{i=1}^{k} c_i
                $$

                如果要估算某一区域的平均密度，可写作：

                \\[
                density = \\frac{N}{S}
                \\]

                ## 4. 风险提示

                - 若连续 3 个采样窗口内 `truck + freight_car > 12`，则应视为高负载区域。
                - 若 `bus` 在主干道左转区聚集，则应重新评估信号配时。
                - 若匝道区域的排队长度在 5 分钟内持续上升，应提升人工巡检优先级。

                风险分级可写成：

                ```text
                low     -> score < 0.35
                medium  -> 0.35 <= score < 0.70
                high    -> score >= 0.70
                ```

                ## 5. 原始结构化片段

                ```json
                {
                  "taskId": 1024,
                  "scene": "logistics_park",
                  "objects": [
                    {"className": "freight_car", "count": 11},
                    {"className": "truck", "count": 7},
                    {"className": "car", "count": 8}
                  ],
                  "metrics": {
                    "precision": 0.91,
                    "recall": 0.88,
                    "f1": 0.895
                  }
                }
                ```

                ## 6. 建议措施

                可以按下列优先级推进：

                - **第一优先级**：优化物流园区装卸口附近的通行组织。
                - **第二优先级**：对匝道短时高峰建立更细粒度的预警阈值。
                - **第三优先级**：针对主干道样本补充更多白天晴天场景，降低域偏移。

                参考链接示例：<https://example.com/report/1024>

                最终建议是：保留现有检测模型主流程不变，优先提高报告渲染稳定性与复杂文本兼容性，确保 AI 输出中出现标题、引用、公式、表格和代码块时，PDF 仍可稳定生成。
                """;
    }
}
