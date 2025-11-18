package com.alibaba.ai.weather.agent;

import com.alibaba.ai.weather.mcp.MCPServer;
import com.alibaba.ai.weather.mcp.WeatherTool;
import com.alibaba.ai.weather.mcp.CitySearchTool;
import com.alibaba.ai.weather.service.WeatherApiService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 增强的天气ReactAgent
 * 集成DeepSeek模型和MCP协议，提供智能天气查询服务
 */
@Component
public class WeatherReactAgent {

    private static final Logger logger = LoggerFactory.getLogger(WeatherReactAgent.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
    private static final AtomicInteger requestCounter = new AtomicInteger(0);

    private final ChatModel chatModel;
    private final MCPServer mcpServer;
    private final WeatherApiService weatherApiService;

    public WeatherReactAgent(@Autowired(required = false) ChatModel chatModel,
                           @Autowired(required = false) WeatherApiService weatherApiService) {
        this.chatModel = chatModel;
        this.weatherApiService = weatherApiService;
        this.mcpServer = new MCPServer();
        
        // 初始化MCP服务器和工具
        initializeMCPServer();
        
        // 启动日志
        logger.info("🌟 ========================================");
        logger.info("🌟 Weather ReactAgent 初始化完成");
        logger.info("🌟 AI模型: {}", chatModel != null ? chatModel.getClass().getSimpleName() : "未配置");
        logger.info("🌟 MCP服务器: 已启动");
        logger.info("🌟 ========================================");
    }

    private void initializeMCPServer() {
        logger.info("🔧 [MCP初始化] 开始初始化MCP服务器...");
        
        try {
            // 注册城市搜索工具
            CitySearchTool citySearchTool = new CitySearchTool();
            mcpServer.registerTool("city_search", citySearchTool);
            logger.info("✅ [MCP工具注册] 城市搜索工具注册成功: city_search");
            
            // 注册天气查询工具
            WeatherTool weatherTool = new WeatherTool(weatherApiService);
            mcpServer.registerTool("weather_query", weatherTool);
            logger.info("✅ [MCP工具注册] 天气查询工具注册成功: weather_query");
            
            // 启动MCP服务器
            mcpServer.start();
            logger.info("🚀 [MCP服务器] MCP服务器启动成功，端口: {}", mcpServer.getPort());
            
        } catch (Exception e) {
            logger.error("❌ [MCP初始化] MCP服务器初始化失败", e);
            throw new RuntimeException("MCP服务器初始化失败", e);
        }
    }

    /**
     * 处理用户查询的主要方法
     * 展示完整的AI Agent工作流程
     */
    public String processQuery(String userInput) {
        int requestId = requestCounter.incrementAndGet();
        String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
        
        logger.info("");
        logger.info("🎯 ==================== 请求 #{} 开始 ====================", requestId);
        logger.info("⏰ [时间戳] {}", timestamp);
        logger.info("👤 [用户输入] {}", userInput);
        
        try {
            // 步骤1: AI意图理解
            String intent = analyzeUserIntent(userInput, requestId);
            
            // 步骤2: Agent决策
            String decision = makeAgentDecision(intent, userInput, requestId);
            
            // 步骤3: MCP工具调用
            String toolResult = executeMCPTool(decision, userInput, requestId);
            
            // 步骤4: 结果处理和返回
            String finalResult = processResult(toolResult, userInput, requestId);
            
            logger.info("✅ [最终结果] {}", finalResult);
            logger.info("🎯 ==================== 请求 #{} 完成 ====================", requestId);
            logger.info("");
            
            return finalResult;
            
        } catch (Exception e) {
            logger.error("❌ [错误] 请求 #{} 处理失败", requestId, e);
            logger.info("🎯 ==================== 请求 #{} 异常结束 ====================", requestId);
            return "抱歉，处理您的请求时出现了错误：" + e.getMessage();
        }
    }

    /**
     * 步骤1: AI意图理解和分析
     */
    private String analyzeUserIntent(String userInput, int requestId) {
        logger.info("🧠 [步骤1] AI意图分析开始...");
        logger.info("📝 [AI输入] 用户查询: {}", userInput);
        
        try {
            // 构建意图分析的prompt
            String intentPrompt = buildIntentAnalysisPrompt(userInput);
            logger.info("🔍 [AI Prompt] {}", intentPrompt);
            
            // 调用AI模型进行意图分析
            logger.info("🤖 [AI调用] 开始调用DeepSeek模型进行意图分析...");
            String aiResponse = chatModel.call(intentPrompt);
            logger.info("🤖 [AI响应] {}", aiResponse);
            
            // 解析AI响应
            String intent = parseIntentFromResponse(aiResponse);
            logger.info("✅ [意图识别] 识别结果: {}", intent);
            
            return intent;
            
        } catch (Exception e) {
            logger.error("❌ [AI分析错误] 意图分析失败", e);
            return "weather_query:北京"; // 默认意图
        }
    }

    /**
     * 步骤2: Agent决策制定
     */
    private String makeAgentDecision(String intent, String userInput, int requestId) {
        logger.info("🎯 [步骤2] Agent决策制定开始...");
        logger.info("📊 [决策输入] 意图: {}, 原始查询: {}", intent, userInput);
        
        String decision;
        if (intent.startsWith("weather_query:")) {
            String city = intent.substring("weather_query:".length());
            decision = "use_weather_tool:" + city;
            logger.info("🌤️ [决策结果] 使用天气查询工具，目标城市: {}", city);
        } else if (intent.equals("city_search")) {
            decision = "use_city_search_tool";
            logger.info("🏙️ [决策结果] 使用城市搜索工具");
        } else if (intent.equals("greeting")) {
            decision = "direct_response:greeting";
            logger.info("👋 [决策结果] 直接回复问候");
        } else {
            decision = "use_weather_tool:北京"; // 默认决策
            logger.info("🔄 [决策结果] 使用默认天气查询（北京）");
        }
        
        logger.info("✅ [Agent决策] 最终决策: {}", decision);
        return decision;
    }

    /**
     * 步骤3: MCP工具执行
     */
    private String executeMCPTool(String decision, String userInput, int requestId) {
        logger.info("🔧 [步骤3] MCP工具执行开始...");
        logger.info("⚙️ [工具决策] {}", decision);
        
        try {
            if (decision.startsWith("use_weather_tool:")) {
                String city = decision.substring("use_weather_tool:".length());
                return executeWeatherTool(city, requestId);
            } else if (decision.equals("use_city_search_tool")) {
                return executeCitySearchTool(userInput, requestId);
            } else if (decision.startsWith("direct_response:")) {
                String responseType = decision.substring("direct_response:".length());
                return handleDirectResponse(responseType, requestId);
            } else {
                logger.warn("⚠️ [工具执行] 未知的决策类型: {}", decision);
                return executeWeatherTool("北京", requestId); // 默认执行
            }
        } catch (Exception e) {
            logger.error("❌ [工具执行错误] MCP工具执行失败", e);
            return "工具执行失败：" + e.getMessage();
        }
    }

    /**
     * 执行天气查询工具
     */
    private String executeWeatherTool(String city, int requestId) {
        logger.info("🌤️ [MCP工具] 执行天气查询工具");
        logger.info("📍 [查询参数] 城市: {}", city);
        
        try {
            // 构建MCP调用参数
            Map<String, Object> params = Map.of("city", city);
            logger.info("📋 [MCP参数] {}", params);
            
            // 调用MCP工具
            logger.info("🔄 [MCP调用] 开始调用weather_query工具...");
            Object result = mcpServer.callTool("weather_query", params);
            logger.info("📊 [MCP结果] {}", result);
            
            String weatherResult = result != null ? result.toString() : "无法获取天气信息";
            logger.info("✅ [工具执行完成] 天气查询结果: {}", weatherResult);
            
            return weatherResult;
            
        } catch (Exception e) {
            logger.error("❌ [天气工具错误] 天气查询工具执行失败", e);
            return "天气查询失败：" + e.getMessage();
        }
    }

    /**
     * 执行城市搜索工具
     */
    private String executeCitySearchTool(String query, int requestId) {
        logger.info("🏙️ [MCP工具] 执行城市搜索工具");
        logger.info("🔍 [搜索参数] 查询: {}", query);
        
        try {
            Map<String, Object> params = Map.of("query", query);
            logger.info("📋 [MCP参数] {}", params);
            
            logger.info("🔄 [MCP调用] 开始调用city_search工具...");
            Object result = mcpServer.callTool("city_search", params);
            logger.info("📊 [MCP结果] {}", result);
            
            String searchResult = result != null ? result.toString() : "未找到相关城市";
            logger.info("✅ [工具执行完成] 城市搜索结果: {}", searchResult);
            
            return searchResult;
            
        } catch (Exception e) {
            logger.error("❌ [城市搜索错误] 城市搜索工具执行失败", e);
            return "城市搜索失败：" + e.getMessage();
        }
    }

    /**
     * 处理直接响应
     */
    private String handleDirectResponse(String responseType, int requestId) {
        logger.info("💬 [直接响应] 处理类型: {}", responseType);
        
        String response;
        switch (responseType) {
            case "greeting":
                response = "您好！我是智能天气助手，可以为您查询天气信息。请告诉我您想了解哪个城市的天气？";
                break;
            default:
                response = "抱歉，我不太理解您的意思。请告诉我您想查询哪个城市的天气？";
        }
        
        logger.info("✅ [直接响应完成] {}", response);
        return response;
    }

    /**
     * 步骤4: 结果处理和格式化
     */
    private String processResult(String toolResult, String userInput, int requestId) {
        logger.info("📝 [步骤4] 结果处理开始...");
        logger.info("📊 [原始结果] {}", toolResult);
        
        try {
            // 这里可以添加结果后处理逻辑
            // 比如格式化、翻译、增强等
            String processedResult = enhanceResult(toolResult, userInput);
            logger.info("✨ [结果增强] {}", processedResult);
            
            return processedResult;
            
        } catch (Exception e) {
            logger.error("❌ [结果处理错误] 结果处理失败", e);
            return toolResult; // 返回原始结果
        }
    }

    /**
     * 构建意图分析的prompt
     */
    private String buildIntentAnalysisPrompt(String userInput) {
        return String.format(
            "分析用户意图，用户输入：'%s'\n" +
            "请返回以下格式之一：\n" +
            "- weather_query:城市名 (如果是天气查询)\n" +
            "- city_search (如果是城市搜索)\n" +
            "- greeting (如果是问候)\n" +
            "只返回分类结果，不要其他解释。",
            userInput
        );
    }

    /**
     * 从AI响应中解析意图
     */
    private String parseIntentFromResponse(String aiResponse) {
        if (aiResponse == null || aiResponse.trim().isEmpty()) {
            return "weather_query:北京";
        }
        
        String response = aiResponse.trim().toLowerCase();
        if (response.startsWith("weather_query:")) {
            return aiResponse.trim();
        } else if (response.contains("city_search")) {
            return "city_search";
        } else if (response.contains("greeting")) {
            return "greeting";
        } else {
            return "weather_query:北京";
        }
    }

    /**
     * 增强结果输出 - 使用DeepSeek模型进行智能加工
     */
    private String enhanceResult(String result, String userInput) {
        try {
            // 构建智能增强的prompt
            String enhancePrompt = buildResultEnhancePrompt(result, userInput);
            
            // 使用ChatModel进行智能加工
            String enhancedResult = chatModel.call(enhancePrompt);
            
            if (enhancedResult != null && !enhancedResult.trim().isEmpty()) {
                logger.info("🤖 [AI增强] 使用DeepSeek模型成功增强结果");
                return enhancedResult.trim();
            } else {
                logger.warn("⚠️ [AI增强] DeepSeek模型返回空结果，使用原始结果");
                return fallbackEnhanceResult(result, userInput);
            }
            
        } catch (Exception e) {
            logger.error("❌ [AI增强] DeepSeek模型调用失败，回退到简单增强: {}", e.getMessage());
            return fallbackEnhanceResult(result, userInput);
        }
    }
    
    /**
     * 构建结果增强的prompt
     */
    private String buildResultEnhancePrompt(String result, String userInput) {
        return String.format(
            "你是一个专业的天气助手，请对以下工具执行结果进行智能加工和优化：\n\n" +
            "用户输入：%s\n" +
            "工具执行结果：%s\n\n" +
            "请按以下要求优化结果：\n" +
            "1. 保持信息的准确性，不要修改具体的数据\n" +
            "2. 使用友好、专业的语言风格\n" +
            "3. 适当添加emoji表情符号增加可读性\n" +
            "4. 如果是天气信息，可以添加穿衣建议或出行提醒\n" +
            "5. 如果是城市搜索结果，可以添加选择提示\n" +
            "6. 保持回复简洁明了，不要过于冗长\n" +
            "7. 直接返回优化后的结果，不要添加额外的解释\n\n" +
            "优化后的结果：",
            userInput, result
        );
    }
    
    /**
     * 回退的简单结果增强逻辑
     */
    private String fallbackEnhanceResult(String result, String userInput) {
        // 简单的结果增强逻辑作为回退方案
        if (result.contains("天气")) {
            return "🌤️ " + result + "\n\n💡 提示：您还可以查询其他城市的天气信息！";
        } else if (result.contains("城市")) {
            return "🏙️ " + result + "\n\n💡 提示：选择一个城市后，我可以为您查询天气！";
        } else {
            return result;
        }
    }

    /**
     * 获取Agent状态信息
     */
    public AgentStatus getStatus() {
        return new AgentStatus(
            chatModel != null && mcpServer.isRunning(),
            mcpServer.getToolCount(),
            requestCounter.get(),
            mcpServer.isRunning() ? "运行中" : "已停止"
        );
    }
    
    /**
     * 获取支持的功能列表
     */
    public java.util.List<String> getSupportedCapabilities() {
        return java.util.Arrays.asList(
            "天气查询 - 支持全国主要城市实时天气",
            "城市搜索 - 智能城市名称匹配",
            "自然语言理解 - 基于DeepSeek模型",
            "MCP协议支持 - 标准化工具调用"
        );
    }
}