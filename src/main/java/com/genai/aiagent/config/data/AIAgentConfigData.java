package com.genai.aiagent.config.data;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.agent")
public class AIAgentConfigData {

    private String uploadDir;
    private DiagramToolsProperties diagramTool;
    private PostureToolsProperties postureTools;

    @Data
    public static class DiagramToolsProperties {
        private Double temperature;
    }

    @Data
    public static class PostureToolsProperties {
        private String url;
        private String env;
    }
}
