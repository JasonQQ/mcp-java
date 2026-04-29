package com.example.mcpdeepseek.service;

import com.example.mcpdeepseek.model.McpTool;
import com.example.mcpdeepseek.tool.CalculatorTool;
import com.example.mcpdeepseek.tool.CurrentTimeTool;
import com.example.mcpdeepseek.tool.WeatherTool;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service to manage MCP tools and convert them to DeepSeek function calling format
 */
@Service
public class ToolService {

    private static final Logger log = LoggerFactory.getLogger(ToolService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final List<McpTool> tools = new ArrayList<>();

    public ToolService() {
        // Register example MCP tools
        tools.add(new CalculatorTool());
        tools.add(new CurrentTimeTool());
        tools.add(new WeatherTool());
        log.info("Registered {} MCP tools: {}", tools.size(),
                tools.stream().map(McpTool::getName).collect(Collectors.joining(", ")));
    }

    /**
     * Convert MCP tools to DeepSeek/OpenAI tools format
     */
    public List<Map<String, Object>> convertToDeepseekTools() {
        List<Map<String, Object>> deepseekTools = new ArrayList<>();

        for (McpTool tool : tools) {
            Map<String, Object> toolMap = new HashMap<>();
            toolMap.put("type", "function");

            Map<String, Object> function = new HashMap<>();
            function.put("name", tool.getName());
            function.put("description", tool.getDescription());
            function.put("parameters", tool.getInputSchema());

            toolMap.put("function", function);
            deepseekTools.add(toolMap);
        }

        return deepseekTools;
    }

    /**
     * Get tool by name for execution
     */
    public Optional<McpTool> getToolByName(String name) {
        return tools.stream()
                .filter(t -> t.getName().equals(name))
                .findFirst();
    }

    /**
     * Execute a tool with given arguments
     */
    public Object executeTool(String toolName, Map<String, Object> arguments) throws Exception {
        Optional<McpTool> toolOpt = getToolByName(toolName);
        if (!toolOpt.isPresent()) {
            throw new IllegalArgumentException("Tool not found: " + toolName);
        }

        McpTool tool = toolOpt.get();
        log.info("Executing MCP tool: {} with args: {}", toolName, arguments);

        try {
            return tool.execute(arguments);
        } catch (Exception e) {
            log.error("Tool execution failed for {}: {}", toolName, e.getMessage(), e);
            throw new RuntimeException("Tool '" + toolName + "' execution failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get all registered tools (for debugging)
     */
    public List<McpTool> getAllTools() {
        return Collections.unmodifiableList(tools);
    }

    /**
     * Parse tool arguments from JSON string
     */
    public Map<String, Object> parseToolArguments(String argumentsJson) {
        if (argumentsJson == null || argumentsJson.trim().isEmpty()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(argumentsJson, Map.class);
        } catch (IOException e) {
            log.error("Failed to parse tool arguments: {}", argumentsJson, e);
            throw new RuntimeException("Invalid tool arguments JSON: " + e.getMessage(), e);
        }
    }
}