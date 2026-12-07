package com.genai.tools.posture;


import io.modelcontextprotocol.spec.McpSchema;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

public class McpContentUtils {
    private final ObjectMapper objectMapper;
    private static final TypeReference<Map<String, Object>> DATA_MAP = new TypeReference<>() {};

    public McpContentUtils(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> asMap(List<McpSchema.Content> parts){
        if (parts == null || parts.isEmpty()) {
            return Map.of("error","EMPTY_CONTENT");
        }

        for(McpSchema.Content content : parts) {
            if (content instanceof McpSchema.TextContent txc) {
                String text = txc.text();
                if (text != null) {
                    String trimed = text.trim();
                    try {

                        if (trimed.startsWith("{") || trimed.startsWith("[")) {
                            return objectMapper.readValue(trimed, DATA_MAP);
                        }

                    } catch (Exception e) {
                        return Map.of("error", "INVALID_JSON");
                    }
                    return Map.of("text", text);
                }
            }
        }

        McpSchema.Content first = parts.getFirst();
        return Map.of("type", first.getClass().getSimpleName());

    }
}
