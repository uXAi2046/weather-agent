package com.alibaba.ai.weather.mcp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * MCP (Model Context Protocol) 服务器
 * 管理和执行MCP工具
 */
public class MCPServer {

    private static final Logger logger = LoggerFactory.getLogger(MCPServer.class);
    
    private final Map<String, MCPTool> tools = new ConcurrentHashMap<>();
    private boolean running = false;
    private final int port = 8080; // 模拟端口

    /**
     * 启动MCP服务器
     */
    public void start() {
        logger.info("🚀 [MCP服务器] 正在启动MCP服务器...");
        logger.info("📡 [服务器配置] 端口: {}", port);
        logger.info("🔧 [服务器配置] 协议版本: MCP 1.0");
        
        this.running = true;
        
        logger.info("✅ [MCP服务器] MCP服务器启动成功");
        logger.info("📊 [服务器状态] 已注册工具数量: {}", tools.size());
        
        // 列出所有已注册的工具
        if (!tools.isEmpty()) {
            logger.info("📋 [已注册工具列表]:");
            tools.forEach((name, tool) -> {
                logger.info("  - 🔧 {}: {}", name, tool.getDescription());
            });
        }
    }

    /**
     * 停止MCP服务器
     */
    public void stop() {
        logger.info("🛑 [MCP服务器] 正在停止MCP服务器...");
        this.running = false;
        logger.info("✅ [MCP服务器] MCP服务器已停止");
    }

    /**
     * 注册MCP工具
     */
    public void registerTool(String name, MCPTool tool) {
        logger.info("📝 [工具注册] 注册工具: {} -> {}", name, tool.getClass().getSimpleName());
        logger.info("📄 [工具描述] {}", tool.getDescription());
        
        tools.put(name, tool);
        
        logger.info("✅ [工具注册] 工具注册成功: {}", name);
        logger.info("📊 [注册统计] 当前已注册工具数量: {}", tools.size());
    }

    /**
     * 调用MCP工具
     */
    public Object callTool(String toolName, Map<String, Object> parameters) {
        logger.info("🔄 [工具调用] 开始调用工具: {}", toolName);
        logger.info("📋 [调用参数] {}", parameters);
        
        if (!running) {
            logger.error("❌ [服务器错误] MCP服务器未运行");
            return "MCP服务器未运行";
        }

        MCPTool tool = tools.get(toolName);
        if (tool == null) {
            logger.error("❌ [工具错误] 工具不存在: {}", toolName);
            logger.info("📋 [可用工具] {}", tools.keySet());
            return "工具不存在: " + toolName;
        }

        try {
            logger.info("⚙️ [工具执行] 执行工具: {} ({})", toolName, tool.getClass().getSimpleName());
            
            // 验证参数
            if (!validateParameters(tool, parameters)) {
                logger.error("❌ [参数验证] 工具参数验证失败");
                return "工具参数验证失败";
            }
            
            // 执行工具
            Object result = tool.execute(parameters);
            
            logger.info("✅ [工具调用] 工具执行成功: {}", toolName);
            logger.info("📊 [执行结果] 结果类型: {}", result != null ? result.getClass().getSimpleName() : "null");
            
            return result;
            
        } catch (Exception e) {
            logger.error("❌ [工具执行异常] 工具执行失败: {}", toolName, e);
            return "工具执行失败: " + e.getMessage();
        }
    }

    /**
     * 验证工具参数
     */
    private boolean validateParameters(MCPTool tool, Map<String, Object> parameters) {
        logger.info("🔍 [参数验证] 验证工具参数...");
        
        try {
            Map<String, Object> schema = tool.getSchema();
            logger.info("📋 [工具Schema] {}", schema);
            
            // 简单的参数验证逻辑
            if (schema.containsKey("required")) {
                String[] requiredParams = (String[]) schema.get("required");
                for (String param : requiredParams) {
                    if (!parameters.containsKey(param) || parameters.get(param) == null) {
                        logger.error("❌ [必需参数缺失] 缺少必需参数: {}", param);
                        return false;
                    }
                }
            }
            
            logger.info("✅ [参数验证] 参数验证通过");
            return true;
            
        } catch (Exception e) {
            logger.error("❌ [验证异常] 参数验证出现异常", e);
            return false;
        }
    }

    /**
     * 获取所有已注册的工具
     */
    public List<Map<String, Object>> listTools() {
        logger.info("📋 [工具列表] 获取已注册工具列表");
        
        List<Map<String, Object>> toolList = new ArrayList<>();
        
        tools.forEach((name, tool) -> {
            Map<String, Object> toolInfo = Map.of(
                "name", name,
                "description", tool.getDescription(),
                "schema", tool.getSchema()
            );
            toolList.add(toolInfo);
        });
        
        logger.info("📊 [工具统计] 返回 {} 个工具信息", toolList.size());
        return toolList;
    }

    /**
     * 获取服务器状态
     */
    public String getServerStatus() {
        String status = running ? "运行中" : "已停止";
        logger.info("📊 [服务器状态] 状态: {}, 端口: {}, 工具数量: {}", status, port, tools.size());
        
        return String.format(
            "MCP服务器状态: %s\n" +
            "端口: %d\n" +
            "已注册工具: %d个\n" +
            "协议版本: MCP 1.0",
            status, port, tools.size()
        );
    }

    /**
     * 检查服务器是否运行
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * 获取服务器端口
     */
    public int getPort() {
        return port;
    }

    /**
     * 获取已注册工具数量
     */
    public int getToolCount() {
        return tools.size();
    }
}