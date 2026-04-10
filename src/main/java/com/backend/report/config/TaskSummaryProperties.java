package com.backend.report.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "summary")
public class TaskSummaryProperties {
    private Integer videoFrameIntervalSeconds = 3;
    private String aiBotName = "TaskSummary";
}
