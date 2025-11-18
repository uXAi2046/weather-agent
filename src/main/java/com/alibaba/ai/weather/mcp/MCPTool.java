package com.alibaba.ai.weather.mcp;

import java.util.Map;

/**
 * MCP工具接口
 * 定义MCP工具的基本规范
 */
public interface MCPTool {
    
    /**
     * 获取工具名称
     * @return 工具名称
     */
    String getName();
    
    /**
     * 获取工具描述
     * @return 工具描述
     */
    String getDescription();
    
    /**
     * 获取工具参数schema
     * @return 参数schema
     */
    Map<String, Object> getSchema();
    
    /**
     * 执行工具
     * @param parameters 工具参数
     * @return 执行结果
     */
    String execute(Map<String, Object> parameters);
}