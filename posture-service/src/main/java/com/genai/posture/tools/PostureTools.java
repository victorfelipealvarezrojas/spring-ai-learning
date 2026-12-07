package com.genai.posture.tools;

import com.genai.posture.dataaccess.service.PostureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
public class PostureTools {

    private final PostureService postureService;

    public PostureTools(PostureService postureService) {
        this.postureService = postureService;
    }

    @Tool(name = "security_posture", description = "Retorna el estado de un servicio por Id y Entorno")
    public Map<String, Object> getPostureServiceIdAndEnv(String serviceId, String env){
        log.info("get posture for id {} and env {}", serviceId, env);
        return postureService.getPosture(serviceId,env);
    }
}
