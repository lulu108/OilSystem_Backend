package com.backend.report.infrastructure.renderer;

import com.backend.report.config.PdfProperties;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;
import org.apache.commons.io.FileUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

/**
 * Markdown转PDF生成器。
 *
 * @author tyuou2
 */
@Component
public class TaskPdfGenerator {

    private final PdfProperties pdfProperties;
    private final Parser parser;
    private final HtmlRenderer renderer;

    public TaskPdfGenerator(PdfProperties pdfProperties) {
        this.pdfProperties = pdfProperties;
        MutableDataSet options = new MutableDataSet();
        this.parser = Parser.builder(options).build();
        this.renderer = HtmlRenderer.builder(options).build();
    }

    public byte[] generatePdf(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            throw new RuntimeException("PDF内容为空");
        }
        String html = renderHtml(markdown);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, null);
            builder.useFastMode();
            registerFont(builder);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("生成PDF失败", e);
        }
    }

    private String renderHtml(String markdown) {
        String body = renderer.render(parser.parse(markdown));
        String css = "body{font-family:'" + safeFontFamily() + "';line-height:1.6;color:#222;}" +
                "h1,h2,h3{margin:16px 0 8px;}" +
                "img{max-width:100%;height:auto;border:1px solid #eee;margin:6px 0;}" +
                "table{width:100%;border-collapse:collapse;}" +
                "th,td{border:1px solid #ddd;padding:6px;}";
        return "<!DOCTYPE html><html><head><meta charset='utf-8'/>" +
                "<style>" + css + "</style></head><body>" + body + "</body></html>";
    }

    private void registerFont(PdfRendererBuilder builder) {
        try {
            File fontFile;
            String customFontPath = pdfProperties.getFontPath();

            // 1. 优先使用配置文件里的自定义绝对路径（给服务器部署留自定义口子）
            if (customFontPath != null && !customFontPath.isBlank()) {
                fontFile = new File(customFontPath);
            } else {
                // 2. 无自定义路径，默认加载项目内打包的思源黑体
                ClassPathResource fontResource = new ClassPathResource("fonts/SourceHanSansSC-Normal.ttf");
                // Spring Boot jar包内无法直接读取File，复制到临时文件兼容
                fontFile = File.createTempFile("source-han-sans", ".ttf");
                FileUtils.copyInputStreamToFile(fontResource.getInputStream(), fontFile);
                fontFile.deleteOnExit(); // 程序退出时自动删除临时文件，不残留
            }

            // 校验字体文件存在，注册到PDF生成器
            if (fontFile.exists() && fontFile.isFile()) {
                builder.useFont(fontFile, safeFontFamily());
            }
        } catch (Exception e) {
            // 字体加载失败不阻断程序，仅打印日志，避免启动/生成失败
            System.err.println("PDF字体加载失败，将使用默认字体：" + e.getMessage());
        }
    }

    private String safeFontFamily() {
        String fontFamily = pdfProperties.getFontFamily();
        if (fontFamily == null || fontFamily.isBlank()) {
            return "sans-serif";
        }
        return fontFamily;
    }
}
