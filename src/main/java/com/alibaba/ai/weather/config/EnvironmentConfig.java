package com.alibaba.ai.weather.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Environment Configuration
 * 
 * 环境配置类，负责加载.env文件中的环境变量
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
@Configuration
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class EnvironmentConfig {

    private static final Logger logger = LoggerFactory.getLogger(EnvironmentConfig.class);

    static {
        System.out.println("🏗️ [环境配置] EnvironmentConfig 静态代码块执行");
        System.out.println("🏗️ [环境配置] 类加载时间: " + System.currentTimeMillis());
    }

    @Autowired(required = false)
    private ConfigurableEnvironment environment;

    public EnvironmentConfig() {
        System.out.println("🏗️ [环境配置] EnvironmentConfig 构造函数被调用 - " + System.currentTimeMillis());
        logger.info("🏗️ [环境配置] EnvironmentConfig 构造函数被调用");
        System.out.println("🏗️ [环境配置] EnvironmentConfig 构造函数被调用 - System.out");
    }

    @PostConstruct
    public void loadEnvironmentVariables() {
        logger.info("🔧 [环境配置] @PostConstruct 方法被调用 - 开始加载环境变量...");
        System.out.println("🔧 [环境配置] @PostConstruct 方法被调用 - 开始加载环境变量... - System.out");
        
        // 尝试加载.env文件
        Path envFile = Paths.get(".env");
        logger.info("🔍 [环境配置] 查找.env文件: {}", envFile.toAbsolutePath());
        
        if (Files.exists(envFile)) {
            try {
                Properties envProperties = new Properties();
                try (FileInputStream fis = new FileInputStream(envFile.toFile())) {
                    envProperties.load(fis);
                }
                
                // 将.env文件中的属性添加到Spring环境中，设置最高优先级
                PropertiesPropertySource propertySource = new PropertiesPropertySource("dotenv", envProperties);
                environment.getPropertySources().addFirst(propertySource);
                
                logger.info("✅ [环境配置] 成功加载.env文件，包含 {} 个环境变量", envProperties.size());
                
                // 验证关键环境变量
                String amapApiKey = envProperties.getProperty("AMAP_API_KEY");
                if (amapApiKey != null && !amapApiKey.trim().isEmpty() && !amapApiKey.equals("your-amap-api-key")) {
                    logger.info("🔑 [环境配置] AMAP_API_KEY已加载: {}****", amapApiKey.substring(0, Math.min(8, amapApiKey.length())));
                } else {
                    logger.warn("⚠️ [环境配置] AMAP_API_KEY未在.env文件中找到或为默认值");
                }
                
                String deepseekApiKey = envProperties.getProperty("DEEPSEEK_API_KEY");
                if (deepseekApiKey != null && !deepseekApiKey.trim().isEmpty() && !deepseekApiKey.equals("your-deepseek-api-key")) {
                    logger.info("🔑 [环境配置] DEEPSEEK_API_KEY已加载: {}****", deepseekApiKey.substring(0, Math.min(8, deepseekApiKey.length())));
                } else {
                    logger.warn("⚠️ [环境配置] DEEPSEEK_API_KEY未在.env文件中找到或为默认值");
                }
                
                // 验证Spring环境中的值
                String springAmapKey = environment.getProperty("AMAP_API_KEY");
                logger.info("🔍 [环境配置] Spring环境中的AMAP_API_KEY: {}", 
                    springAmapKey != null ? springAmapKey.substring(0, Math.min(8, springAmapKey.length())) + "****" : "null");
                
            } catch (IOException e) {
                logger.error("❌ [环境配置] 加载.env文件失败: {}", e.getMessage());
            }
        } else {
            logger.warn("⚠️ [环境配置] .env文件不存在: {}", envFile.toAbsolutePath());
        }
        
        logger.info("🔧 [环境配置] 环境变量加载完成");
    }
}