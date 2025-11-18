package com.alibaba.ai.weather.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import java.util.Map;
import java.util.HashMap;

/**
 * AI模型配置类
 * 配置DeepSeek模型和相关AI组件
 */
@Configuration
@ConditionalOnProperty(name = "spring.ai.alibaba.deepseek.enabled", havingValue = "true", matchIfMissing = true)
public class AIConfig {

    private static final Logger logger = LoggerFactory.getLogger(AIConfig.class);

    @Value("${spring.ai.alibaba.deepseek.api-key:}")
    private String deepseekApiKey;
    
    @Value("${spring.ai.alibaba.deepseek.chat.api-key:}")
    private String chatApiKey;

    /**
     * 配置DeepSeek聊天模型
     */
    @Bean
    @Primary
    public ChatModel chatModel() {
        String apiKey = chatApiKey != null && !chatApiKey.isEmpty() ? chatApiKey : deepseekApiKey;
        logger.info("🔑 [AI Config] 使用的DeepSeek API Key: {}...", apiKey != null ? apiKey.substring(0, Math.min(10, apiKey.length())) : "null");
        
        if (apiKey == null || apiKey.isEmpty() || "your-deepseek-api-key".equals(apiKey)) {
            logger.warn("⚠️ [AI Config] DeepSeek API Key未配置或使用默认值，使用Mock模型");
            return new MockChatModel();
        }
        
        // 测试API连接
        if (testDeepSeekConnection(apiKey)) {
            logger.info("🚀 [AI Config] 使用真实的DeepSeek模型进行AI对话");
            return new DeepSeekChatModel(apiKey);
        } else {
            logger.warn("⚠️ [AI Config] DeepSeek API连接失败，使用Mock模型");
            return new MockChatModel();
        }
    }
    
    /**
     * 测试DeepSeek API连接
     */
    private boolean testDeepSeekConnection(String apiKey) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat");
            requestBody.put("messages", new Object[]{
                Map.of("role", "user", "content", "Hello")
            });
            requestBody.put("max_tokens", 10);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                "https://api.deepseek.com/v1/chat/completions",
                HttpMethod.POST,
                entity,
                String.class
            );
            
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            logger.error("DeepSeek API连接测试失败: {}", e.getMessage());
            return false;
        }
    }
}