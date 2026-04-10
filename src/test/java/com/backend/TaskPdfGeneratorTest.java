package com.backend;

import com.backend.report.config.PdfProperties;
import com.backend.report.infrastructure.renderer.TaskPdfGenerator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
}
