package com.example.mcpdeepseek.tool;

import com.example.mcpdeepseek.model.McpTool;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Example MCP Tool: Get current time
 */
public class CurrentTimeTool implements McpTool {

    private static final Logger log = LoggerFactory.getLogger(CurrentTimeTool.class);

    @Override
    public String getName() {
        return "get_current_time";
    }

    @Override
    public String getDescription() {
        return "Get the current date and time in various formats. Useful for time-sensitive queries.";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        Map<String, Object> properties = new HashMap<>();
        Map<String, Object> formatProp = new HashMap<>();
        formatProp.put("type", "string");
        formatProp.put("enum", new String[]{"iso", "readable", "timestamp"});
        formatProp.put("description", "Output format: iso, readable, or timestamp");
        formatProp.put("default", "readable");
        properties.put("format", formatProp);
        schema.put("properties", properties);
        return schema;
    }

    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        log.info("Executing get_current_time with args: {}", arguments);

        String format = (String) arguments.getOrDefault("format", "readable");
        LocalDateTime now = LocalDateTime.now();
        String timeStr;

        switch (format.toLowerCase()) {
            case "iso":
                timeStr = now.toString();
                break;
            case "timestamp":
                timeStr = String.valueOf(System.currentTimeMillis());
                break;
            case "readable":
            default:
                timeStr = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                break;
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("current_time", timeStr);
        resultMap.put("format", format);
        resultMap.put("timestamp", System.currentTimeMillis());
        return resultMap;
    }

    @JsonProperty("name")
    @Override
    public String getToolName() {
        return getName();
    }
}