package com.alibaba.ai.weather.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * DeepSeek ChatModel实现
 * 直接调用DeepSeek API
 */
public class DeepSeekChatModel implements ChatModel {

    private static final Logger logger = LoggerFactory.getLogger(DeepSeekChatModel.class);
    
    private final String apiKey;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public DeepSeekChatModel(String apiKey) {
        this.apiKey = apiKey;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        try {
            String userMessage = prompt.getInstructions().get(0).getText();
            logger.info("🤖 [DeepSeek AI] 接收到用户输入: {}", userMessage);
            
            // 构建请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat");
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "user", "content", userMessage));
            requestBody.put("messages", messages);
            
            requestBody.put("max_tokens", 2000);
            requestBody.put("temperature", 0.7);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                "https://api.deepseek.com/v1/chat/completions",
                HttpMethod.POST,
                entity,
                String.class
            );
            
            // 解析响应
            JsonNode responseJson = objectMapper.readTree(response.getBody());
            String content = responseJson.path("choices").get(0).path("message").path("content").asText();
            
            logger.info("🤖 [DeepSeek AI] 生成回复: {}", content);
            
            Generation generation = new Generation(new AssistantMessage(content));
            return new ChatResponse(List.of(generation));
            
        } catch (Exception e) {
            logger.error("DeepSeek API调用失败: {}", e.getMessage(), e);
            // 返回错误信息
            Generation generation = new Generation(new AssistantMessage("抱歉，AI服务暂时不可用，请稍后重试。"));
            return new ChatResponse(List.of(generation));
        }
    }

    @Override
    public String call(String message) {
        try {
            logger.info("🤖 [DeepSeek AI] 简单调用 - 输入: {}", message);
            
            // 构建请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat");
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "user", "content", message));
            requestBody.put("messages", messages);
            
            requestBody.put("max_tokens", 2000);
            requestBody.put("temperature", 0.7);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                "https://api.deepseek.com/v1/chat/completions",
                HttpMethod.POST,
                entity,
                String.class
            );
            
            // 解析响应
            JsonNode responseJson = objectMapper.readTree(response.getBody());
            String content = responseJson.path("choices").get(0).path("message").path("content").asText();
            
            logger.info("🤖 [DeepSeek AI] 简单调用 - 输出: {}", content);
            return content;
            
        } catch (Exception e) {
            logger.error("DeepSeek API简单调用失败: {}", e.getMessage(), e);
            return "抱歉，AI服务暂时不可用，请稍后重试。";
        }
    }
}