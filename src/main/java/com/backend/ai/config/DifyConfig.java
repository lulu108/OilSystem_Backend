// backer/src/main/java/com/example/backer/config/DifyConfig.java
package com.backend.ai.config;

import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Data
@Component
@ConditionalOnProperty(prefix = "oilfield", name = "dify-enabled", havingValue = "true")
@ConfigurationProperties(prefix = "dify")
public class DifyConfig {
    private Map<String, BotConfig> bots;

    @Data
    public static class BotConfig {
        private String url;
        private String apiKey;
    }

    public BotConfig getBot(String botName) {
        if (bots == null) {
            return null;
        }
        return bots.get(botName);
    }
}
