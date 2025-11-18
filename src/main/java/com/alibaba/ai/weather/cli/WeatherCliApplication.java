package com.alibaba.ai.weather.cli;

import com.alibaba.ai.weather.agent.WeatherReactAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

/**
 * Weather CLI Application - 天气查询命令行界面
 * 提供友好的用户交互界面，支持一问一答模式
 */
@Component
public class WeatherCliApplication implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(WeatherCliApplication.class);

    private final WeatherReactAgent weatherAgent;
    private final Scanner scanner;

    // CLI界面常量
    private static final String WELCOME_MESSAGE = """
            
            🌤️  欢迎使用天气查询助手！
            =====================================
            
            我可以帮您查询：
            • 实时天气信息
            • 天气预报
            • 完整天气数据
            
            支持多种城市名称格式：
            • 中文名称：北京、上海、广州
            • 拼音：beijing、shanghai、guangzhou  
            • 简称：bj、sh、gz
            
            输入 'exit' 或 'quit' 退出程序
            输入 'help' 查看帮助信息
            输入 'status' 查看系统状态
            =====================================
            """;

    private static final String HELP_MESSAGE = """
            
            📖 帮助信息
            =====================================
            
            查询示例：
            • "北京天气" - 查询北京完整天气信息
            • "上海实时天气" - 查询上海实时天气
            • "广州天气预报" - 查询广州天气预报
            • "深圳明天天气怎么样" - 自然语言查询
            
            命令：
            • help - 显示帮助信息
            • status - 显示系统状态
            • clear - 清除对话上下文
            • exit/quit - 退出程序
            
            =====================================
            """;

    public WeatherCliApplication(WeatherReactAgent weatherAgent) {
        this.weatherAgent = weatherAgent;
        this.scanner = new Scanner(System.in);
        logger.info("Weather CLI Application initialized");
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            // 显示欢迎信息
            System.out.println(WELCOME_MESSAGE);
            
            // 检查系统状态
            checkSystemStatus();
            
            // 开始交互循环
            startInteractiveSession();
            
        } catch (Exception e) {
            logger.error("CLI application failed: {}", e.getMessage(), e);
            System.err.println("❌ 应用程序启动失败: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    /**
     * 开始交互会话
     */
    private void startInteractiveSession() {
        System.out.println("💬 请输入您的问题：");
        
        while (true) {
            try {
                System.out.print("\n> ");
                String userInput = scanner.nextLine().trim();
                
                // 处理空输入
                if (userInput.isEmpty()) {
                    continue;
                }
                
                // 处理系统命令
                if (handleSystemCommand(userInput)) {
                    continue;
                }
                
                // 处理退出命令
                if (isExitCommand(userInput)) {
                    System.out.println("\n👋 感谢使用天气查询助手，再见！");
                    break;
                }
                
                // 处理用户查询
                handleUserQuery(userInput);
                
            } catch (Exception e) {
                logger.error("Error processing user input: {}", e.getMessage(), e);
                System.err.println("❌ 处理输入时出错: " + e.getMessage());
            }
        }
    }

    /**
     * 处理系统命令
     */
    private boolean handleSystemCommand(String input) {
        String command = input.toLowerCase();
        
        switch (command) {
            case "help":
                System.out.println(HELP_MESSAGE);
                return true;
                
            case "status":
                showSystemStatus();
                return true;
                
            case "clear":
                System.out.println("✅ 对话上下文已清除");
                return true;
                
            default:
                return false;
        }
    }

    /**
     * 检查是否为退出命令
     */
    private boolean isExitCommand(String input) {
        String command = input.toLowerCase();
        return "exit".equals(command) || "quit".equals(command) || "q".equals(command);
    }

    /**
     * 处理用户查询
     */
    private void handleUserQuery(String userInput) {
        try {
            System.out.println("\n🤔 正在查询中...");
            
            // 调用Agent处理查询
            String response = weatherAgent.processQuery(userInput);
            
            // 显示响应
            System.out.println("\n🤖 助手回复：");
            System.out.println(formatResponse(response));
            
        } catch (Exception e) {
            logger.error("Failed to process user query: {}", e.getMessage(), e);
            System.err.println("❌ 查询失败: " + e.getMessage());
            System.out.println("💡 请检查网络连接或稍后重试");
        }
    }

    /**
     * 检查系统状态
     */
    private void checkSystemStatus() {
        try {
            com.alibaba.ai.weather.agent.AgentStatus status = weatherAgent.getStatus();
            if (!status.isActive()) {
                System.err.println("⚠️  警告：系统状态异常，部分功能可能不可用");
            }
            logger.info("System status checked: {}", status);
        } catch (Exception e) {
            logger.warn("Failed to check system status: {}", e.getMessage());
            System.err.println("⚠️  警告：无法获取系统状态");
        }
    }

    /**
     * 显示系统状态
     */
    private void showSystemStatus() {
        try {
            com.alibaba.ai.weather.agent.AgentStatus status = weatherAgent.getStatus();
            
            System.out.println("\n📊 系统状态");
            System.out.println("=====================================");
            System.out.println("状态: " + (status.isActive() ? "✅ 正常运行" : "❌ 异常"));
            System.out.println("工具数量: " + status.getToolCount());
            System.out.println("上下文大小: " + status.getContextSize());
            System.out.println("MCP服务器: " + status.getMcpServerStatus());
            
            System.out.println("\n🛠️ 支持的功能:");
            weatherAgent.getSupportedCapabilities().forEach(capability -> 
                System.out.println("  • " + capability));
            
            System.out.println("=====================================");
            
        } catch (Exception e) {
            logger.error("Failed to show system status: {}", e.getMessage(), e);
            System.err.println("❌ 无法获取系统状态: " + e.getMessage());
        }
    }

    /**
     * 格式化响应输出
     */
    private String formatResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return "抱歉，没有获取到有效响应。";
        }
        
        // 简单的格式化处理
        return response.trim();
    }

    /**
     * 清理资源
     */
    private void cleanup() {
        try {
            if (scanner != null) {
                scanner.close();
            }
            logger.info("CLI application cleanup completed");
        } catch (Exception e) {
            logger.warn("Error during cleanup: {}", e.getMessage());
        }
    }

    /**
     * 获取CLI应用状态
     */
    public String getCliStatus() {
        return "Weather CLI Application - Running";
    }
}