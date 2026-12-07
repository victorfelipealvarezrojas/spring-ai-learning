package com.genai.aiagent.tools.posture;


import com.genai.aiagent.config.data.AIAgentConfigData;
import com.genai.aiagent.tools.posture.records.PostureArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class PostureTools {
    private final WebClient webClient;
    private final AIAgentConfigData.PostureToolsProperties postureToolsProperties;

    public PostureTools(WebClient.Builder builder, AIAgentConfigData aiAgentConfigData) {
        this.webClient = builder.baseUrl(aiAgentConfigData.getPostureTools().getUrl()).build();
        this.postureToolsProperties = aiAgentConfigData.getPostureTools();
    }


    @Tool(name = "security_posture", description = "Devuelve el estado de un servicio según su ID y entorno.")
    Map<String, Object> getSecurityPosture(PostureArgs postureArgs) {
        try {
            if (postureArgs == null) {
                return Collections.emptyMap();
            }
            log.info("Calling security_posture tool with service id: {}", postureArgs.serviceId());
            return this.webClient.get()
                    .uri(uri -> uri.queryParam("env", postureToolsProperties.getEnv()).build(postureArgs.serviceId()))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                    })
                    .block();
        } catch (Exception e) {
            log.error("Error in posture service tool", e);
            return Map.of("error", "POSTURE_SERVICE_CALL_FAILED", "message", e.getMessage());
        }
    }


}
