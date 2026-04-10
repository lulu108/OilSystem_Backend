package com.backend.detection.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Detection module configuration properties.
 */
@Data
@Component
@ConfigurationProperties(prefix = "detect")
public class DetectionProperties {

    private Python python = new Python();
    private Integer batchMax = 50;
    private String zipPrefix = "detect-zip";

    @Data
    public static class Python {
        private String rgbUrl;
        private String fusionUrl;
    }
}
