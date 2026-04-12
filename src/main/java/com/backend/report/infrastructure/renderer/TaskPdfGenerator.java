package com.backend.report.infrastructure.renderer;

import com.backend.report.config.PdfProperties;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.vladsch.flexmark.ext.autolink.AutolinkExtension;
import com.vladsch.flexmark.ext.gfm.strikethrough.StrikethroughExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.parser.ParserEmulationProfile;
import com.vladsch.flexmark.util.data.MutableDataSet;
import org.apache.commons.io.FileUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Markdown转PDF生成器。
 *
 * @author tyuou2
 */
@Component
public class TaskPdfGenerator {
    private static final Pattern BLOCK_DOLLAR_MATH = Pattern.compile("(?s)\\$\\$\\s*(.+?)\\s*\\$\\$");
    private static final Pattern BLOCK_BRACKET_MATH = Pattern.compile("(?s)\\\\\\[\\s*(.+?)\\s*\\\\\\]");
    private static final Pattern INLINE_DOLLAR_MATH = Pattern.compile("(?<!\\\\)\\$(?!\\$)(.+?)(?<!\\\\)\\$");
    private static final Pattern INLINE_BRACKET_MATH = Pattern.compile("(?s)\\\\\\((.+?)\\\\\\)");

    private final PdfProperties pdfProperties;
    private final Parser parser;
    private final HtmlRenderer renderer;

    public TaskPdfGenerator(PdfProperties pdfProperties) {
        this.pdfProperties = pdfProperties;
        MutableDataSet options = new MutableDataSet();
        options.setFrom(ParserEmulationProfile.GITHUB_DOC);
        options.set(Parser.EXTENSIONS, List.of(
                TablesExtension.create(),
                AutolinkExtension.create(),
                StrikethroughExtension.create()
        ));
        options.set(HtmlRenderer.SOFT_BREAK, "<br />\n");
        this.parser = Parser.builder(options).build();
        this.renderer = HtmlRenderer.builder(options).build();
    }

    public byte[] generatePdf(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            throw new RuntimeException("PDF内容为空");
        }
        String html = renderHtml(normalizeMarkdown(markdown));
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
                "p,ul,ol{margin:10px 0;}" +
                "img{max-width:100%;height:auto;border:1px solid #eee;margin:6px 0;}" +
                "table{width:100%;border-collapse:collapse;}" +
                "th,td{border:1px solid #ddd;padding:6px;vertical-align:top;}" +
                "pre{white-space:pre-wrap;background:#f7f7f7;padding:10px;border-radius:4px;}" +
                "code{font-family:'" + safeFontFamily() + "', monospace;background:#f7f7f7;padding:1px 4px;border-radius:3px;}" +
                ".math-block{margin:12px 0;padding:10px 12px;border-left:3px solid #999;background:#fafafa;}" +
                ".math-block .math-title{display:block;margin-bottom:6px;font-weight:600;}" +
                ".math-block code,.math-inline{background:transparent;padding:0;}";
        return "<!DOCTYPE html><html><head><meta charset='utf-8'/>" +
                "<style>" + css + "</style></head><body>" + body + "</body></html>";
    }

    private String normalizeMarkdown(String markdown) {
        String normalized = markdown.replace("\r\n", "\n").replace('\r', '\n');
        StringBuilder result = new StringBuilder();
        StringBuilder segment = new StringBuilder();
        boolean inFence = false;

        for (String line : normalized.split("\n", -1)) {
            if (isFenceBoundary(line)) {
                result.append(inFence ? segment : rewriteMathSegments(segment.toString()));
                segment.setLength(0);
                inFence = !inFence;
                result.append(line).append('\n');
                continue;
            }
            segment.append(line).append('\n');
        }

        if (segment.length() > 0) {
            result.append(inFence ? segment : rewriteMathSegments(segment.toString()));
        }
        return result.toString();
    }

    private boolean isFenceBoundary(String line) {
        String trimmed = line.stripLeading();
        return trimmed.startsWith("```") || trimmed.startsWith("~~~");
    }

    private String rewriteMathSegments(String content) {
        String rewritten = replacePattern(content, BLOCK_DOLLAR_MATH, true);
        rewritten = replacePattern(rewritten, BLOCK_BRACKET_MATH, true);
        rewritten = replacePattern(rewritten, INLINE_BRACKET_MATH, false);
        return replacePattern(rewritten, INLINE_DOLLAR_MATH, false);
    }

    private String replacePattern(String content, Pattern pattern, boolean block) {
        Matcher matcher = pattern.matcher(content);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String math = matcher.group(1) == null ? "" : matcher.group(1).trim();
            String replacement = block ? toMathBlock(math) : toMathInline(math);
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private String toMathBlock(String math) {
        return "\n<div class=\"math-block\"><span class=\"math-title\">公式</span><code>" +
                escapeHtml(math) +
                "</code></div>\n";
    }

    private String toMathInline(String math) {
        return "<code class=\"math-inline\">" + escapeHtml(math) + "</code>";
    }

    private String escapeHtml(String text) {
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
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
