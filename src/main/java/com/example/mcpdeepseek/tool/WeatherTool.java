package com.example.mcpdeepseek.tool;

import com.example.mcpdeepseek.model.McpTool;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Example MCP Tool: Mock weather information (for demo purposes)
 */
public class WeatherTool implements McpTool {

    private static final Logger log = LoggerFactory.getLogger(WeatherTool.class);
    private final Random random = new Random();

    @Override
    public String getName() {
        return "get_weather";
    }

    @Override
    public String getDescription() {
        return "Get current weather information for a given city. Returns temperature, condition and humidity.";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        Map<String, Object> properties = new HashMap<>();
        Map<String, Object> cityProp = new HashMap<>();
        cityProp.put("type", "string");
        cityProp.put("description", "City name to get weather for");
        properties.put("city", cityProp);
        schema.put("properties", properties);
        schema.put("required", new String[]{"city"});
        return schema;
    }

    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        log.info("Executing get_weather with args: {}", arguments);

        String city = (String) arguments.get("city");
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City parameter is required");
        }

        // Mock weather data
        String[] conditions = {"sunny", "cloudy", "rainy", "partly cloudy", "snowy"};
        int temp = 15 + random.nextInt(25); // 15-40 C
        String condition = conditions[random.nextInt(conditions.length)];
        int humidity = 40 + random.nextInt(50); // 40-90%

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("city", city);
        resultMap.put("temperature_c", temp);
        resultMap.put("condition", condition);
        resultMap.put("humidity_percent", humidity);
        resultMap.put("timestamp", System.currentTimeMillis());

        log.info("Weather for {}: {}°C, {}", city, temp, condition);
        return resultMap;
    }

    @JsonProperty("name")
    @Override
    public String getToolName() {
        return getName();
    }
}