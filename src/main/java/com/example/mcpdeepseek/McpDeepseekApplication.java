package com.example.mcpdeepseek;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.example.mcpdeepseek")
public class McpDeepseekApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpDeepseekApplication.class, args);
        System.out.println("🚀 MCP DeepSeek Example started successfully!");
        System.out.println("Visit http://localhost:8080/api/chat to test tool calling.");
    }
}