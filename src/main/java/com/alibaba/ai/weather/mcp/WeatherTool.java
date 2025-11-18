package com.alibaba.ai.weather.mcp;

import com.alibaba.ai.weather.service.WeatherApiService;
import com.alibaba.ai.weather.model.WeatherInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 天气查询MCP工具
 * 实现天气信息查询功能，集成真实的高德天气API
 */
@Component
public class WeatherTool implements MCPTool {

    private static final Logger logger = LoggerFactory.getLogger(WeatherTool.class);
    
    private final WeatherApiService weatherApiService;
    
    @Autowired
    public WeatherTool(WeatherApiService weatherApiService) {
        this.weatherApiService = weatherApiService;
    }

    @Override
    public String getName() {
        return "weather_query";
    }

    @Override
    public String getDescription() {
        return "查询指定城市的实时天气信息";
    }

    @Override
    public Map<String, Object> getSchema() {
        return Map.of(
            "type", "object",
            "properties", Map.of(
                "city", Map.of(
                    "type", "string",
                    "description", "要查询天气的城市名称"
                )
            ),
            "required", new String[]{"city"}
        );
    }

    @Override
    public String execute(Map<String, Object> parameters) {
        logger.info("🌤️ [天气工具] 开始执行天气查询...");
        logger.info("📋 [工具参数] {}", parameters);

        try {
            String city = (String) parameters.get("city");
            if (city == null || city.trim().isEmpty()) {
                logger.error("❌ [参数错误] 城市名称不能为空");
                return "城市名称不能为空";
            }

            logger.info("🔍 [查询城市] {}", city);
            
            // 调用真实的高德天气API
            logger.info("🌐 [API调用] 正在调用高德天气API...");
            
            return weatherApiService.getLiveWeatherByCityName(city)
                    .map(result -> {
                        if (result.isSuccess()) {
                            WeatherInfo weatherInfo = result.getWeatherInfo();
                            if (weatherInfo != null && weatherInfo.getLives() != null && !weatherInfo.getLives().isEmpty()) {
                                WeatherInfo.LiveWeather liveWeather = weatherInfo.getLives().get(0);
                                logger.info("📊 [API响应] 天气数据获取成功");
                                logger.info("🌡️ [天气信息] 温度: {}°C, 天气: {}, 湿度: {}%", 
                                        liveWeather.getTemperature(), liveWeather.getWeather(), liveWeather.getHumidity());
                                
                                String formattedResult = formatWeatherResult(city, liveWeather);
                                logger.info("✅ [工具执行完成] 天气查询成功");
                                return formattedResult;
                            } else {
                                logger.warn("⚠️ [API响应] 天气数据为空");
                                return "获取天气数据失败：API返回数据为空";
                            }
                        } else {
                            logger.error("❌ [API调用失败] {}", result.getErrorMessage());
                            return "天气查询失败：" + result.getErrorMessage();
                        }
                    })
                    .doOnError(error -> {
                        logger.error("❌ [API调用异常] 天气查询出现异常", error);
                    })
                    .onErrorReturn("天气查询失败：API调用异常")
                     .block(); // 阻塞等待结果

        } catch (Exception e) {
            logger.error("❌ [工具执行失败] 天气查询出现异常", e);
            return "天气查询失败：" + e.getMessage();
        }
    }



    /**
     * 格式化天气结果
     */
    private String formatWeatherResult(String city, WeatherInfo.LiveWeather liveWeather) {
        return String.format(
            "%s当前天气：\n" +
            "🌡️ 温度：%s°C\n" +
            "☁️ 天气：%s\n" +
            "💧 湿度：%s%%\n" +
            "🌬️ 风向：%s\n" +
            "💨 风力：%s级\n" +
            "📍 省份：%s\n" +
            "🏙️ 城市：%s\n" +
            "📅 更新时间：%s",
            city, 
            liveWeather.getTemperature(), 
            liveWeather.getWeather(), 
            liveWeather.getHumidity(),
            liveWeather.getWindDirection(), 
            liveWeather.getWindPower(),
            liveWeather.getProvince(),
            liveWeather.getCity(),
            liveWeather.getReportTime()
        );
    }


}