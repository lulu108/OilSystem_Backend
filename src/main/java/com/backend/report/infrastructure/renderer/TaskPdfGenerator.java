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
import org.scilab.forge.jlatexmath.TeXConstants;
import org.scilab.forge.jlatexmath.TeXFormula;
import org.scilab.forge.jlatexmath.TeXIcon;
import org.apache.commons.io.FileUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import javax.imageio.ImageIO;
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
    private static final int INLINE_MATH_SIZE = 18;
    private static final int BLOCK_MATH_SIZE = 22;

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
                "img.math-inline-img{display:inline-block;vertical-align:middle;border:none;margin:0 2px;}" +
                "img.math-block-img{display:block;max-width:none;border:none;margin:0 auto;}" +
                "table{width:100%;border-collapse:collapse;}" +
                "th,td{border:1px solid #ddd;padding:6px;vertical-align:top;}" +
                "pre{white-space:pre-wrap;background:#f7f7f7;padding:12px 14px;border-radius:4px;line-height:1.65;" +
                "font-family:'Courier New','Consolas','Liberation Mono',monospace;margin:12px 0;}" +
                "pre code{display:block;background:transparent;padding:0;border-radius:0;line-height:1.65;" +
                "font-family:'Courier New','Consolas','Liberation Mono',monospace;font-size:12px;}" +
                "code{font-family:'Courier New','Consolas','Liberation Mono',monospace;background:#f7f7f7;padding:1px 4px;border-radius:3px;}" +
                ".math-block{margin:12px 0;padding:10px 12px;background:#fafafa;text-align:center;}" +
                ".math-fallback{font-family:'" + safeFontFamily() + "', monospace;background:transparent;padding:0;}";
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
        rewritten = replacePattern(rewritten, INLINE_DOLLAR_MATH, false);
        return rewriteStandaloneMathLines(rewritten);
    }

    private String rewriteStandaloneMathLines(String content) {
        StringBuilder result = new StringBuilder();
        for (String line : content.split("\n", -1)) {
            String trimmed = line.trim();
            if (looksLikeStandaloneMath(trimmed)) {
                result.append(toMathBlock(trimmed)).append('\n');
            } else {
                result.append(line).append('\n');
            }
        }
        return result.toString();
    }

    private boolean looksLikeStandaloneMath(String line) {
        if (line.isEmpty()) {
            return false;
        }
        if (line.startsWith("#") || line.startsWith("-") || line.startsWith("*")
                || line.startsWith(">") || line.startsWith("|")) {
            return false;
        }
        boolean hasLatexToken = line.contains("\\") || line.contains("^") || line.contains("_");
        boolean hasMathOperator = line.contains("=") || line.contains("+")
                || line.contains("-") || line.contains("/");
        return hasLatexToken && hasMathOperator;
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
        String imageTag = renderMathImageTag(math, true);
        return "\n<div class=\"math-block\">" + imageTag + "</div>\n";
    }

    private String toMathInline(String math) {
        return renderMathImageTag(math, false);
    }

    private String renderMathImageTag(String math, boolean block) {
        try {
            String dataUri = renderFormulaToDataUri(math, block);
            String cssClass = block ? "math-block-img" : "math-inline-img";
            return "<img class='" + cssClass + "' alt='formula' src='" + dataUri + "' />";
        } catch (Exception ex) {
            return "<code class=\"math-fallback\">" + escapeHtml(math) + "</code>";
        }
    }

    private String renderFormulaToDataUri(String math, boolean block) throws IOException {
        TeXFormula formula = new TeXFormula(math);
        TeXIcon icon = formula.createTeXIcon(TeXConstants.STYLE_DISPLAY, block ? BLOCK_MATH_SIZE : INLINE_MATH_SIZE);
        icon.setInsets(new Insets(2, 2, 2, 2));

        BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
            graphics.setColor(Color.BLACK);
            icon.paintIcon(null, graphics, 0, 0);
        } finally {
            graphics.dispose();
        }

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", outputStream);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(outputStream.toByteArray());
        }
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
            return "Source Han Sans SC";
        }
        return fontFamily;
    }
}
