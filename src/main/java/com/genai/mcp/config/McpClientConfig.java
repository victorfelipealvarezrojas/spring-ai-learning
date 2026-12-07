package com.genai.mcp.config;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class McpClientConfig {
    @Bean("posture")
    McpSyncClient postureClientAlias(List<McpSyncClient> mcpSyncClient){
        // spring-ai-mcp-client
        return mcpSyncClient.stream()
                .filter(client -> client.getClientInfo().name().endsWith("- posture"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No MCP client found with alias 'posture'"));
    }
}
