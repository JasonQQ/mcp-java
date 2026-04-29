package com.example.mcpdeepseek.service;

import com.example.mcpdeepseek.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Core service for DeepSeek integration with MCP tool calling support.
 * Handles:
 * - Tool conversion from MCP to DeepSeek function calls
 * - Multi-turn dialogue with tool execution loop
 * - Comprehensive error handling
 */
@Service
public class DeepSeekChatService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekChatService.class);
    private static final int MAX_ITERATIONS = 5;

    private final ToolService toolService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url}")
    private String apiUrl;

    @Value("${deepseek.model:deepseek-chat}")
    private String model;

    @Value("${deepseek.temperature:0.7}")
    private double temperature;

    @Value("${deepseek.max-tokens:2000}")
    private int maxTokens;

    @Value("${mcp.tool.max-iterations:5}")
    private int maxIterations;

    private CloseableHttpClient httpClient;

    public DeepSeekChatService(ToolService toolService) {
        this.toolService = toolService;
    }

    @PostConstruct
    public void init() {
        this.httpClient = HttpClients.createDefault();
        log.info("DeepSeekChatService initialized with model: {}, max iterations: {}", model, maxIterations);
        log.info("Available MCP tools: {}", toolService.getAllTools().size());
    }

    /**
     * Process chat with full MCP tool calling and multi-turn support
     */
    public String chatWithTools(String userMessage) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", "You are a helpful AI assistant with access to MCP tools. " +
                "Use tools when necessary to provide accurate information. " +
                "Always reason step by step and provide clear explanations."));

        messages.add(new ChatMessage("user", userMessage));

        return processConversation(messages, 0);
    }

    /**
     * Core multi-turn conversation processor with tool calling loop
     */
    private String processConversation(List<ChatMessage> messages, int iteration) {
        if (iteration >= maxIterations) {
            return "Maximum tool call iterations reached. Please try a simpler query or refine your request.";
        }

        try {
            // Convert MCP tools to DeepSeek format
            List<Map<String, Object>> deepseekTools = toolService.convertToDeepseekTools();

            DeepSeekRequest request = new DeepSeekRequest(model, messages, deepseekTools, temperature, maxTokens);

            String responseJson = callDeepseekApi(request);
            DeepSeekResponse response = objectMapper.readValue(responseJson, DeepSeekResponse.class);

            if (response.getChoices() == null || response.getChoices().isEmpty()) {
                return "No response from AI model.";
            }

            DeepSeekResponse.Choice choice = response.getChoices().get(0);
            ChatMessage assistantMessage = choice.getMessage();

            // Add assistant message to history
            messages.add(assistantMessage);

            // Check if there are tool calls
            if (assistantMessage.getToolCalls() != null && !assistantMessage.getToolCalls().isEmpty()) {
                log.info("Model requested {} tool calls. Processing...", assistantMessage.getToolCalls().size());

                // Execute each tool call and add results to conversation
                for (ToolCall toolCall : assistantMessage.getToolCalls()) {
                    try {
                        String toolResult = executeToolCall(toolCall);
                        // Add tool response message
                        ChatMessage toolMessage = new ChatMessage("tool", toolResult);
                        toolMessage.setToolCallId(toolCall.getId());
                        messages.add(toolMessage);
                    } catch (Exception e) {
                        log.error("Tool call execution failed: {}", e.getMessage());
                        // Add error as tool result to allow model to continue
                        ChatMessage errorMessage = new ChatMessage("tool",
                            "Error executing tool: " + e.getMessage());
                        errorMessage.setToolCallId(toolCall.getId());
                        messages.add(errorMessage);
                    }
                }

                // Continue conversation with tool results (recursive for multi-turn)
                return processConversation(messages, iteration + 1);
            } else {
                // No more tool calls, return final content
                String finalContent = assistantMessage.getContent();
                if (finalContent == null || finalContent.trim().isEmpty()) {
                    finalContent = "I have processed your request using available tools.";
                }
                log.info("Final response generated after {} iterations", iteration);
                return finalContent;
            }

        } catch (Exception e) {
            log.error("Error in conversation processing", e);
            return handleError(e, iteration);
        }
    }

    /**
     * Execute a single tool call from model
     */
    private String executeToolCall(ToolCall toolCall) throws Exception {
        FunctionCall function = toolCall.getFunction();
        if (function == null || function.getName() == null) {
            throw new IllegalArgumentException("Invalid tool call: missing function name");
        }

        String toolName = function.getName();
        String argsJson = function.getArguments();

        log.debug("Executing tool call: {} with args: {}", toolName, argsJson);

        Map<String, Object> arguments;
        try {
            arguments = toolService.parseToolArguments(argsJson != null ? argsJson : "{}");
        } catch (Exception e) {
            arguments = new HashMap<>();
            log.warn("Failed to parse arguments, using empty map");
        }

        Object result = toolService.executeTool(toolName, arguments);

        // Convert result to string for model
        if (result instanceof String) {
            return (String) result;
        } else {
            try {
                return objectMapper.writeValueAsString(result);
            } catch (JsonProcessingException e) {
                return result.toString();
            }
        }
    }

    /**
     * Call DeepSeek API using Apache HttpClient
     */
    private String callDeepseekApi(DeepSeekRequest request) throws IOException {
        HttpPost httpPost = new HttpPost(apiUrl);
        httpPost.setHeader("Content-Type", "application/json");
        httpPost.setHeader("Authorization", "Bearer " + apiKey);

        String requestJson = objectMapper.writeValueAsString(request);
        log.debug("Sending request to DeepSeek: {}", requestJson.substring(0, Math.min(200, requestJson.length())) + "...");

        StringEntity entity = new StringEntity(requestJson, StandardCharsets.UTF_8);
        httpPost.setEntity(entity);

        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);

            if (statusCode >= 400) {
                log.error("DeepSeek API error: {} - {}", statusCode, responseBody);
                throw new RuntimeException("DeepSeek API error: " + statusCode + " - " + responseBody);
            }

            return responseBody;
        }
    }

    /**
     * Comprehensive error handling
     */
    private String handleError(Exception e, int iteration) {
        String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown error";

        if (errorMsg.contains("API key") || errorMsg.contains("401") || errorMsg.contains("unauthorized")) {
            return "Authentication error. Please check your DeepSeek API key in application.properties.";
        } else if (errorMsg.contains("rate limit") || errorMsg.contains("429")) {
            return "Rate limit exceeded. Please try again later.";
        } else if (errorMsg.contains("tool") || errorMsg.contains("Tool")) {
            return "Tool execution error: " + errorMsg + ". The system has recovered and can continue with other tools.";
        } else {
            return String.format("An error occurred during processing (iteration %d): %s. " +
                    "Please check logs for details or try a different query.", iteration, errorMsg);
        }
    }

    /**
     * Simple chat without tools for testing
     */
    public String simpleChat(String message) {
        try {
            List<ChatMessage> messages = new ArrayList<>();
            messages.add(new ChatMessage("system", "You are a helpful assistant."));
            messages.add(new ChatMessage("user", message));

            DeepSeekRequest request = new DeepSeekRequest(model, messages, null, temperature, maxTokens);
            String responseJson = callDeepseekApi(request);
            DeepSeekResponse response = objectMapper.readValue(responseJson, DeepSeekResponse.class);

            if (response.getChoices() != null && !response.getChoices().isEmpty()) {
                ChatMessage msg = response.getChoices().get(0).getMessage();
                return msg.getContent() != null ? msg.getContent() : "No content received.";
            }
            return "No response received from model.";
        } catch (Exception e) {
            log.error("Simple chat failed", e);
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Cleanup
     */
    public void shutdown() {
        try {
            if (httpClient != null) {
                httpClient.close();
            }
        } catch (IOException e) {
            log.warn("Error closing HTTP client", e);
        }
    }
}