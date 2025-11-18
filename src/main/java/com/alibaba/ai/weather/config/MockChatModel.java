package com.alibaba.ai.weather.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.ModelOptionsUtils;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Mock ChatModel for development and testing
 * 模拟聊天模型，用于开发和测试环境
 */
public class MockChatModel implements ChatModel {

    private static final Logger logger = LoggerFactory.getLogger(MockChatModel.class);

    @Override
    public ChatResponse call(Prompt prompt) {
        String userMessage = prompt.getInstructions().get(0).getText();
        logger.info("🤖 [Mock AI] 接收到用户输入: {}", userMessage);
        
        // 模拟AI推理过程
        String response = generateMockResponse(userMessage);
        logger.info("🤖 [Mock AI] 生成回复: {}", response);
        
        Generation generation = new Generation(new AssistantMessage(response));
        return new ChatResponse(List.of(generation));
    }

    @Override
    public String call(String message) {
        logger.info("🤖 [Mock AI] 简单调用 - 输入: {}", message);
        String response = generateMockResponse(message);
        logger.info("🤖 [Mock AI] 简单调用 - 输出: {}", response);
        return response;
    }

    private String generateMockResponse(String userMessage) {
        // 模拟不同类型的响应
        if (userMessage.contains("天气") || userMessage.contains("weather")) {
            if (userMessage.contains("北京") || userMessage.contains("beijing")) {
                return "weather_query:北京";
            } else if (userMessage.contains("上海") || userMessage.contains("shanghai")) {
                return "weather_query:上海";
            } else if (userMessage.contains("广州") || userMessage.contains("guangzhou")) {
                return "weather_query:广州";
            } else {
                return "weather_query:unknown_city";
            }
        } else if (userMessage.contains("城市") || userMessage.contains("city")) {
            return "city_search";
        } else if (userMessage.contains("你好") || userMessage.contains("hello")) {
            return "greeting";
        } else {
            return "weather_query:北京"; // 默认返回北京天气查询
        }
    }
}