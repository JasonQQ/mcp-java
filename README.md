# MCP DeepSeek Spring Boot Example

A demonstration project using **Spring Boot 2.0.9**, **Java 8**, and a custom **MCP (Model Context Protocol)** implementation integrated with **DeepSeek** LLM.

This project showcases:
- **Tool calling mechanism**: MCP tools are dynamically converted to DeepSeek's function calling format (`tools` parameter in chat completions API)
- **Multi-turn dialogue handling**: The system supports iterative tool calls where the model can reason, call tools, receive results, and continue until a final answer is produced
- **Complete error handling**: Robust handling for tool execution failures, API errors, JSON parsing issues, rate limits, authentication problems, etc.

## Features Implemented

### 1. MCP Tool System
- `McpTool` interface defining name, description, JSON schema, and execution logic
- Dynamic registration of tools
- Automatic conversion to OpenAI-compatible function definitions for DeepSeek

### 2. Available Tools (MCP-style)
- **calculator**: Performs add, subtract, multiply, divide operations
- **get_current_time**: Returns current time in multiple formats
- **get_weather**: Mock weather service for any city (demo data)

### 3. DeepSeek Integration
- Uses official DeepSeek API (`https://api.deepseek.com/v1/chat/completions`)
- Compatible with `deepseek-chat` model which supports tool calling
- Multi-turn conversation loop with up to 5 iterations
- Full support for tool call results fed back to the model

### 4. Error Handling
- Tool execution exceptions
- API call failures (4xx, 5xx, network issues)
- JSON parsing errors for tool arguments
- Authentication and rate limit specific messages
- Graceful degradation - model can continue even if some tools fail

## Quick Start

### 1. Prerequisites
- Java 8
- Maven 3.6+
- DeepSeek API Key (get from https://platform.deepseek.com/)

### 2. Configuration
Update `src/main/resources/application.properties`:

```properties
deepseek.api.key=sk-your-deepseek-api-key-here
deepseek.model=deepseek-chat
# Other settings are pre-configured
```

### 3. Build and Run

```bash
# Build
mvn clean package

# Run
java -jar target/mcp-deepseek-example-1.0.0-SNAPSHOT.jar
```

Or use Spring Boot Maven plugin:

```bash
mvn spring-boot:run
```

### 4. Test the API

**List available tools:**
```bash
curl http://localhost:8080/api/tools
```

**Simple chat (no tools):**
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello, how are you?"}'
```

**MCP Tool Calling (main feature):**
```bash
curl -X POST http://localhost:8080/api/chat/tools \
  -H "Content-Type: application/json" \
  -d '{"message": "What is 15 multiplied by 23? Also tell me the current time and weather in Beijing."}'
```

**Example queries to test tool calling:**
- "Calculate 25 * 4 and tell me the current time"
- "What's the weather like in Shanghai right now?"
- "What time is it? Then add 100 and 250"
- Complex multi-turn: "Use tools to help me solve: what's 456 divided by 12, and what's the weather in the capital of France?"

## How It Works

1. **Tool Conversion**: `ToolService.convertToDeepseekTools()` transforms `McpTool` instances into the `tools` array expected by DeepSeek API.
2. **Dynamic Selection**: DeepSeek model decides which tools to call based on user query and tool descriptions/schemas.
3. **Multi-turn Loop**: 
   - Send prompt + tools to model
   - If `tool_calls` present in response, execute tools
   - Append tool results as `role: "tool"` messages
   - Repeat until model provides final text response (`finish_reason: "stop"`)
4. **Error Resilience**: Each step has try-catch with specific recovery paths. Tool failures are reported back to model so it can adjust.

## Project Structure

```
src/main/java/com/example/mcpdeepseek/
├── McpDeepseekApplication.java     # Main Spring Boot app
├── model/                          # DTOs for API, messages, tools
│   ├── McpTool.java
│   ├── ChatMessage.java
│   ├── ToolCall.java
│   ├── DeepSeekRequest.java
│   └── DeepSeekResponse.java
├── tool/                           # Concrete MCP tool implementations
│   ├── CalculatorTool.java
│   ├── CurrentTimeTool.java
│   └── WeatherTool.java
├── service/
│   ├── ToolService.java            # Tool registry & conversion
│   └── DeepSeekChatService.java    # Core logic with multi-turn + error handling
└── controller/
    └── ChatController.java         # REST endpoints
```

## Key Implementation Highlights

- **MCP Compatibility**: Tools follow MCP-like schema with input validation and structured outputs
- **Java 8 + Spring Boot 2.0.9 Compatible**: No newer language features or Spring AI dependencies
- **Stateless HTTP Client**: Uses Apache HttpClient for reliable API calls
- **Logging**: Comprehensive SLF4J logging for debugging tool calls and API interactions
- **Configurable**: Max iterations, temperature, model, etc. via properties

## Limitations & Notes

- This is a **custom implementation** simulating MCP tool protocol since official MCP Java SDK requires Java 17+ and Spring Boot 3+
- Weather tool returns mock data (no real API calls)
- DeepSeek API key required for full functionality
- Rate limits apply per DeepSeek account
- For production, consider connection pooling, retries, input validation, security

## Extending the Project

To add new MCP tools:
1. Implement `McpTool` interface
2. Add to `ToolService` constructor
3. The conversion and execution logic automatically picks it up

Example tool calls are fully dynamic based on the model's reasoning.

---

**Powered by DeepSeek + Custom MCP Tool Protocol Simulation**

For questions or enhancements, refer to the code comments and service implementations.
