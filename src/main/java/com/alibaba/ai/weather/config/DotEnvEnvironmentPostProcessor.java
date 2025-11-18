package com.alibaba.ai.weather.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.Ordered;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * DotEnv Environment Post Processor
 * 
 * 在Spring Boot启动早期加载.env文件中的环境变量
 * 实现EnvironmentPostProcessor接口，确保在所有配置加载之前执行
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
public class DotEnvEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(DotEnvEnvironmentPostProcessor.class);

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        System.out.println("🔧 [DotEnv处理器] 开始加载.env文件...");
        logger.info("🔧 [DotEnv处理器] 开始加载.env文件...");
        
        // 尝试加载.env文件
        Path envFile = Paths.get(".env");
        System.out.println("🔍 [DotEnv处理器] 查找.env文件: " + envFile.toAbsolutePath());
        logger.info("🔍 [DotEnv处理器] 查找.env文件: " + envFile.toAbsolutePath());
        
        if (Files.exists(envFile)) {
            try {
                Properties envProperties = new Properties();
                try (FileInputStream fis = new FileInputStream(envFile.toFile())) {
                    envProperties.load(fis);
                }
                
                // 将.env文件中的属性添加到Spring环境中，设置最高优先级
                PropertiesPropertySource propertySource = new PropertiesPropertySource("dotenv", envProperties);
                environment.getPropertySources().addFirst(propertySource);
                
                System.out.println("✅ [DotEnv处理器] 成功加载.env文件，包含 " + envProperties.size() + " 个环境变量");
                
                // 验证关键环境变量
                String amapApiKey = envProperties.getProperty("AMAP_API_KEY");
                if (amapApiKey != null && !amapApiKey.trim().isEmpty() && !amapApiKey.equals("your-amap-api-key")) {
                    System.out.println("🔑 [DotEnv处理器] AMAP_API_KEY已加载: " + amapApiKey.substring(0, Math.min(8, amapApiKey.length())) + "****");
                } else {
                    System.out.println("⚠️ [DotEnv处理器] AMAP_API_KEY未在.env文件中找到或为默认值");
                }
                
                String deepseekApiKey = envProperties.getProperty("DEEPSEEK_API_KEY");
                if (deepseekApiKey != null && !deepseekApiKey.trim().isEmpty() && !deepseekApiKey.equals("your-deepseek-api-key")) {
                    System.out.println("🔑 [DotEnv处理器] DEEPSEEK_API_KEY已加载: " + deepseekApiKey.substring(0, Math.min(8, deepseekApiKey.length())) + "****");
                } else {
                    System.out.println("⚠️ [DotEnv处理器] DEEPSEEK_API_KEY未在.env文件中找到或为默认值");
                }
                
                // 验证Spring环境中的值
                String springAmapKey = environment.getProperty("AMAP_API_KEY");
                System.out.println("🔍 [DotEnv处理器] Spring环境中的AMAP_API_KEY: " + 
                    (springAmapKey != null ? springAmapKey.substring(0, Math.min(8, springAmapKey.length())) + "****" : "null"));
                
            } catch (IOException e) {
                System.err.println("❌ [DotEnv处理器] 加载.env文件失败: " + e.getMessage());
            }
        } else {
            System.out.println("⚠️ [DotEnv处理器] .env文件不存在: " + envFile.toAbsolutePath());
        }
        
        System.out.println("🔧 [DotEnv处理器] 环境变量加载完成");
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}