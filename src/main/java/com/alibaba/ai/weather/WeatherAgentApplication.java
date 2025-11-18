package com.alibaba.ai.weather;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.alibaba.ai.weather.config.EnvironmentConfig;

/**
 * Weather Agent Application Main Class
 * <br />
 * 基于Spring AI Alibaba框架的天气查询Agent应用程序入口
 * 集成DeepSeek模型和MCP协议，提供智能天气查询服务
 * <br />
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
  @SpringBootApplication
  @ConfigurationPropertiesScan
  @ComponentScan(basePackages = {"com.alibaba.ai.weather"})
  @Import(EnvironmentConfig.class)
  public class WeatherAgentApplication {

  private static final Logger logger = LoggerFactory.getLogger(WeatherAgentApplication.class);

  static {
      System.out.println("🚀 [应用启动] WeatherAgentApplication 静态代码块执行");
      System.out.println("🔍 [应用启动] 检查 EnvironmentConfig 类: " + EnvironmentConfig.class.getName());
  }

  public static void main(String[] args) {
      System.out.println("🚀 [应用启动] main 方法开始执行");
      logger.info("🚀 [应用启动] main 方法开始执行");
      
      // 设置系统属性，优化启动性能
      System.setProperty("spring.main.lazy-initialization", "true");

      // 启动Spring Boot应用
      SpringApplication app = new SpringApplication(WeatherAgentApplication.class);
      
      // 设置应用程序属性
      app.setLogStartupInfo(true);
      app.setRegisterShutdownHook(true);
      
      System.out.println("🚀 [应用启动] 即将启动 Spring Boot 应用");
      logger.info("🚀 [应用启动] 即将启动 Spring Boot 应用");
      
      // 运行应用程序
      app.run(args);
  }

  @Component
  public static class InitializationComponent {
  private static final Logger logger = LoggerFactory.getLogger(InitializationComponent.class);

   @Autowired(required = false)
   private Object cityDataService;
   
   @Autowired(required = false)
   private Object weatherService;
   
   @Autowired(required = false)
   private Object weatherReactAgent;
   
   @PostConstruct
   public void init() {
       logger.info("=== Weather Agent 启动 ===");
       logger.info("系统状态检查...");
       
       // 检查城市数据服务
       logger.info("城市数据服务状态: {}", cityDataService != null ? "正常" : "异常");
       
       // 检查天气服务
       logger.info("天气服务状态: {}", weatherService != null ? "正常" : "异常");
       
       // 检查ReactAgent
       logger.info("ReactAgent状态: {}", weatherReactAgent != null ? "正常" : "异常");
       
       // 初始化Enhanced ReactAgent
       if (weatherReactAgent != null) {
           try {
               weatherReactAgent.getClass().getMethod("initialize").invoke(weatherReactAgent);
           } catch (Exception e) {
               logger.warn("ReactAgent初始化失败: {}", e.getMessage());
           }
       }
       
       logger.info("=== 系统初始化完成 ===");
       logger.info("欢迎使用天气查询助手！");
       logger.info("请输入您的问题（例如：查询北京天气情况）：");
   }

  }
  }

