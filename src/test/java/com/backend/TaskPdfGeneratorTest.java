package com.backend;

import com.backend.report.config.PdfProperties;
import com.backend.report.infrastructure.renderer.TaskPdfGenerator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TaskPdfGeneratorTest {

    @Test
    void generatesPdfFromMarkdown() {
        PdfProperties properties = new PdfProperties();
        properties.setFontFamily("sans-serif");
        TaskPdfGenerator generator = new TaskPdfGenerator(properties);
        byte[] pdf = generator.generatePdf("# 测试\n\n这是PDF生成测试。\n");
        Assertions.assertNotNull(pdf);
        Assertions.assertTrue(pdf.length > 100);
    }

    @Test
    void generatesPdfFromComplexMarkdownWithLatexTablesAndCode() {
        PdfProperties properties = new PdfProperties();
        properties.setFontFamily("sans-serif");
        TaskPdfGenerator generator = new TaskPdfGenerator(properties);

        String markdown = complexMarkdown();

        byte[] pdf = generator.generatePdf(markdown);
        Assertions.assertNotNull(pdf);
        Assertions.assertTrue(pdf.length > 100);
    }

    @Test
    void writesComplexMarkdownPdfForManualInspection() throws IOException {
        PdfProperties properties = new PdfProperties();
        properties.setFontFamily("sans-serif");
        TaskPdfGenerator generator = new TaskPdfGenerator(properties);

        byte[] pdf = generator.generatePdf(complexMarkdown());
        Path output = Path.of("target", "manual-check", "report-render-sample.pdf");
        Files.createDirectories(output.getParent());
        Files.write(output, pdf);

        Assertions.assertTrue(Files.exists(output));
        Assertions.assertTrue(Files.size(output) > 100);
    }

    private String complexMarkdown() {
        return """
                # 检测任务总结报告

                ## AI分析结论

                - 车辆总数满足公式 $N=\\sum_{i=1}^{k} c_i$
                - 密度指标可表示为：

                $$
                density = \\frac{N}{A}
                $$

                | 类别 | 数量 | 备注 |
                | --- | ---: | --- |
                | car | 12 | 主干道 |
                | freight\\_car | 3 | 仓储区 |

                ```json
                {"status":"ok","message":"markdown with latex should still render"}
                ```

                也支持括号公式 \\(score = \\frac{tp}{tp + fp}\\) 和块公式：

                \\[
                F_1 = \\frac{2PR}{P+R}
                \\]
                """;
    }
}
