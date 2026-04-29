package com.example.mcpdeepseek.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * MCP Tool interface - simulates MCP tool definition
 * Used to convert to DeepSeek/OpenAI function calling format
 */
public interface McpTool {

    String getName();

    String getDescription();

    Map<String, Object> getInputSchema();

    Object execute(Map<String, Object> arguments) throws Exception;

    @JsonProperty("name")
    default String getToolName() {
        return getName();
    }
}