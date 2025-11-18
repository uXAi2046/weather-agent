package com.alibaba.ai.weather.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * City Data Initializer
 * 
 * 城市数据初始化器，在应用启动时自动加载城市数据
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
@Component
@Order(1) // 确保在其他组件之前初始化
public class CityDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(CityDataInitializer.class);

    private final CityDataService cityDataService;

    public CityDataInitializer(CityDataService cityDataService) {
        this.cityDataService = cityDataService;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("开始初始化城市数据...");
        
        try {
            // 触发城市数据加载
            int cityCount = cityDataService.getAllCities().size();
            logger.info("城市数据初始化完成，共加载 {} 个城市", cityCount);
            
            // 输出一些统计信息
            logStatistics();
            
        } catch (Exception e) {
            logger.error("城市数据初始化失败", e);
            throw new RuntimeException("Failed to initialize city data", e);
        }
    }

    /**
     * 输出统计信息
     */
    private void logStatistics() {
        try {
            int totalCities = cityDataService.getAllCities().size();
            
            // 按级别统计
            long provinceCount = cityDataService.getAllCities().stream()
                    .filter(city -> "province".equals(city.getLevel()))
                    .count();
            
            long cityCount = cityDataService.getAllCities().stream()
                    .filter(city -> "city".equals(city.getLevel()))
                    .count();
            
            long districtCount = cityDataService.getAllCities().stream()
                    .filter(city -> "district".equals(city.getLevel()))
                    .count();
            
            logger.info("📊 城市数据统计: 总计={}, 省级={}, 市级={}, 区县级={}", 
                    totalCities, provinceCount, cityCount, districtCount);
            
            // 移除测试查询，只保留统计信息
            
        } catch (Exception e) {
            logger.warn("输出统计信息时发生错误", e);
        }
    }

    /**
     * 测试常见城市的查询功能（已禁用）
     */
    private void testCommonCities() {
        // 移除启动时的测试查询日志，只保留城市数据加载统计
        // 测试功能已禁用，避免启动时输出过多日志
    }
}