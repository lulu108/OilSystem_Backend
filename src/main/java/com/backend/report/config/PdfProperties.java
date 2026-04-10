package com.backend.report.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "pdf")
public class PdfProperties {
    private String fontPath;
    private String fontFamily;
}
