package com.alibaba.ai.weather.mcp;

import com.alibaba.ai.weather.service.WeatherApiService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * MCP工具注册配置
 * 负责注册所有MCP工具到Spring容器中
 */
@Configuration
public class McpToolRegistry {

    /**
     * 注册天气查询工具
     */
    @Bean
    public WeatherTool weatherTool(WeatherApiService weatherApiService) {
        return new WeatherTool(weatherApiService);
    }

    /**
     * 获取所有已注册的工具
     */
    @Bean
    public List<WeatherTool> weatherTools(WeatherTool weatherTool) {
        return List.of(weatherTool);
    }
}