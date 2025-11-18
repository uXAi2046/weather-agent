package com.alibaba.ai.weather.mcp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Weather MCP Server - 天气查询MCP服务器
 * 简化的MCP服务器实现
 */
@Component
public class WeatherMcpServer {

    private static final Logger logger = LoggerFactory.getLogger(WeatherMcpServer.class);

    private final List<WeatherTool> weatherTools;
    private final WeatherTool weatherTool;

    public WeatherMcpServer(List<WeatherTool> weatherTools, WeatherTool weatherTool) {
        this.weatherTools = weatherTools;
        this.weatherTool = weatherTool;
        logger.info("Weather MCP Server initialized with {} tools", weatherTools.size());
    }

    /**
     * 调用工具
     */
    public Object callTool(String toolName, Map<String, Object> arguments) {
        try {
            logger.info("Received tool call request: {}", toolName);
            
            // 验证工具名称
            if (!isToolSupported(toolName)) {
                return createErrorResult("不支持的工具: " + toolName);
            }

            // 执行工具调用
            Object result = executeToolCall(toolName, arguments);
            
            logger.info("Tool call completed successfully: {}", toolName);
            return result;

        } catch (Exception e) {
            logger.error("Tool call failed: {}", e.getMessage(), e);
            return createErrorResult("工具调用失败: " + e.getMessage());
        }
    }

    /**
     * 列出所有工具
     */
    public List<Map<String, Object>> listTools() {
        try {
            logger.info("Received list tools request");
            
            List<Map<String, Object>> toolInfos = weatherTools.stream()
                    .map(this::createToolInfo)
                    .toList();

            logger.info("Listed {} tools", toolInfos.size());
            return toolInfos;

        } catch (Exception e) {
            logger.error("Failed to list tools: {}", e.getMessage(), e);
            throw new RuntimeException("获取工具列表失败", e);
        }
    }

    /**
     * 检查工具是否支持
     */
    private boolean isToolSupported(String toolName) {
        return weatherTools.stream()
                .anyMatch(tool -> tool.getName().equals(toolName));
    }

    /**
     * 执行工具调用
     */
    private Object executeToolCall(String toolName, Map<String, Object> arguments) {
        WeatherTool tool = weatherTools.stream()
                .filter(t -> t.getName().equals(toolName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("工具不存在: " + toolName));

        return tool.execute(arguments);
    }

    /**
     * 创建工具信息
     */
    private Map<String, Object> createToolInfo(WeatherTool tool) {
        return Map.of(
            "name", tool.getName(),
            "description", tool.getDescription(),
            "inputSchema", tool.getSchema()
        );
    }

    /**
     * 创建错误结果
     */
    private Map<String, Object> createErrorResult(String errorMessage) {
        return Map.of(
            "error", true,
            "message", errorMessage
        );
    }

    /**
     * 格式化内容
     */
    private String formatContent(Object content) {
        if (content == null) {
            return "无数据";
        }
        
        if (content instanceof String) {
            return (String) content;
        }
        
        return content.toString();
    }

    /**
     * 获取服务器状态信息
     */
    public String getServerStatus() {
        return String.format("Weather MCP Server - 运行中 (工具数量: %d)", weatherTools.size());
    }

    /**
     * 获取支持的工具列表
     */
    public List<String> getSupportedTools() {
        return weatherTools.stream()
                .map(WeatherTool::getName)
                .toList();
    }
}