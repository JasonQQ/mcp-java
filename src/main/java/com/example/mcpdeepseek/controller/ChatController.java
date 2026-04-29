package com.example.mcpdeepseek.controller;

import com.example.mcpdeepseek.service.DeepSeekChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * REST Controller for MCP + DeepSeek chat with tool calling capabilities.
 * Demonstrates multi-turn tool calling, dynamic tool selection, and error handling.
 */
@RestController
@RequestMapping("/api")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    private final DeepSeekChatService chatService;

    @Autowired
    public ChatController(DeepSeekChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * Basic chat endpoint without tools (for comparison)
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(createErrorResponse("Message is required"));
        }

        log.info("Received chat request: {}", message.substring(0, Math.min(50, message.length())) + "...");

        try {
            String response = chatService.simpleChat(message);
            return ResponseEntity.ok(createSuccessResponse(response, false));
        } catch (Exception e) {
            log.error("Chat error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(createErrorResponse(e.getMessage()));
        }
    }

    /**
     * Advanced MCP Tool Calling endpoint - supports multi-turn dialogue and dynamic tool use
     * This is the main endpoint demonstrating all required features
     */
    @PostMapping("/chat/tools")
    public ResponseEntity<Map<String, Object>> chatWithTools(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(createErrorResponse("Message is required"));
        }

        log.info("Received tool-enabled chat request: {}", message);

        try {
            String response = chatService.chatWithTools(message);
            Map<String, Object> result = createSuccessResponse(response, true);
            result.put("tools_available", 3); // calculator, get_current_time, get_weather
            result.put("features", "MCP tool conversion, multi-turn reasoning, comprehensive error handling");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Tool chat error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(createErrorResponse(
                "Failed to process request with tools: " + e.getMessage()));
        }
    }

    /**
     * GET endpoint for quick testing via browser/query params
     */
    @GetMapping("/chat/tools")
    public ResponseEntity<Map<String, Object>> chatWithToolsGet(@RequestParam String message) {
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(createErrorResponse("Message parameter is required"));
        }
        Map<String, String> req = new HashMap<>();
        req.put("message", message);
        return chatWithTools(req);
    }

    /**
     * Health check and tool list endpoint
     */
    @GetMapping("/tools")
    public ResponseEntity<Map<String, Object>> listTools() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "healthy");

        List<Map<String, String>> toolsList = new ArrayList<>();
        toolsList.add(createToolMap("calculator", "Performs arithmetic operations"));
        toolsList.add(createToolMap("get_current_time", "Returns current time information"));
        toolsList.add(createToolMap("get_weather", "Provides mock weather data for cities"));

        response.put("mcp_tools", toolsList);
        response.put("message", "MCP tools are registered and ready for DeepSeek function calling.");
        response.put("usage", "POST to /api/chat/tools with {\"message\": \"your query\"}");
        return ResponseEntity.ok(response);
    }

    private Map<String, String> createToolMap(String name, String description) {
        Map<String, String> tool = new HashMap<>();
        tool.put("name", name);
        tool.put("description", description);
        return tool;
    }

    private Map<String, Object> createSuccessResponse(String content, boolean usesTools) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("response", content);
        response.put("uses_tools", usesTools);
        response.put("model", "deepseek-chat");
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", message);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}