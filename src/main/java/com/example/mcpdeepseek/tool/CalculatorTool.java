package com.example.mcpdeepseek.tool;

import com.example.mcpdeepseek.model.McpTool;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Example MCP Tool: Calculator for basic arithmetic operations
 */
public class CalculatorTool implements McpTool {

    private static final Logger log = LoggerFactory.getLogger(CalculatorTool.class);

    @Override
    public String getName() {
        return "calculator";
    }

    @Override
    public String getDescription() {
        return "Perform basic arithmetic calculations. Supports add, subtract, multiply, divide.";
    }

    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        Map<String, Object> properties = new HashMap<>();
        Map<String, Object> operationProp = new HashMap<>();
        operationProp.put("type", "string");
        operationProp.put("enum", new String[]{"add", "subtract", "multiply", "divide"});
        operationProp.put("description", "The arithmetic operation to perform");
        properties.put("operation", operationProp);
        Map<String, Object> aProp = new HashMap<>();
        aProp.put("type", "number");
        aProp.put("description", "First number");
        properties.put("a", aProp);
        Map<String, Object> bProp = new HashMap<>();
        bProp.put("type", "number");
        bProp.put("description", "Second number");
        properties.put("b", bProp);
        schema.put("properties", properties);
        schema.put("required", new String[]{"operation", "a", "b"});
        return schema;
    }

    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        log.info("Executing calculator with args: {}", arguments);

        String operation = (String) arguments.get("operation");
        Number aNum = (Number) arguments.get("a");
        Number bNum = (Number) arguments.get("b");

        if (operation == null || aNum == null || bNum == null) {
            throw new IllegalArgumentException("Missing required parameters: operation, a, b");
        }

        double a = aNum.doubleValue();
        double b = bNum.doubleValue();
        double result;

        switch (operation.toLowerCase()) {
            case "add":
                result = a + b;
                break;
            case "subtract":
                result = a - b;
                break;
            case "multiply":
                result = a * b;
                break;
            case "divide":
                if (b == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                result = a / b;
                break;
            default:
                throw new IllegalArgumentException("Unknown operation: " + operation);
        }

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("operation", operation);
        resultMap.put("a", a);
        resultMap.put("b", b);
        resultMap.put("result", result);
        return resultMap;
    }

    @JsonProperty("name")
    @Override
    public String getToolName() {
        return getName();
    }
}