package com.example.mcpdeepseek.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Request payload for DeepSeek Chat Completions API
 */
public class DeepSeekRequest {

    private String model;
    private List<ChatMessage> messages;
    private List<Map<String, Object>> tools;
    private Double temperature;
    private Integer maxTokens;

    @JsonProperty("tool_choice")
    private String toolChoice = "auto";

    public DeepSeekRequest() {}

    public DeepSeekRequest(String model, List<ChatMessage> messages, List<Map<String, Object>> tools,
                          Double temperature, Integer maxTokens) {
        this.model = model;
        this.messages = messages;
        this.tools = tools;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }

    // Getters and Setters
    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }

    public List<Map<String, Object>> getTools() {
        return tools;
    }

    public void setTools(List<Map<String, Object>> tools) {
        this.tools = tools;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    @JsonProperty("max_tokens")
    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }

    @JsonProperty("tool_choice")
    public String getToolChoice() {
        return toolChoice;
    }

    public void setToolChoice(String toolChoice) {
        this.toolChoice = toolChoice;
    }
}