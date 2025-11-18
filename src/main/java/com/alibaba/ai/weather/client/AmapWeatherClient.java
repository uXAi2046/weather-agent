package com.alibaba.ai.weather.client;

import com.alibaba.ai.weather.config.WeatherProperties;
import com.alibaba.ai.weather.model.WeatherInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

/**
 * Amap Weather API Client
 * 
 * 高德地图天气API客户端，负责调用高德地图的天气接口
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
@Component
public class AmapWeatherClient {

    private static final Logger logger = LoggerFactory.getLogger(AmapWeatherClient.class);

    // 高德地图天气API端点
    private static final String WEATHER_BASE_URL = "https://restapi.amap.com/v3/weather";
    private static final String LIVE_WEATHER_PATH = "/weatherInfo";
    private static final String FORECAST_WEATHER_PATH = "/weatherInfo";

    private final WebClient amapWebClient;
    private final WeatherProperties weatherProperties;

    public AmapWeatherClient(@Qualifier("amapWebClient") WebClient amapWebClient, WeatherProperties weatherProperties) {
        this.amapWebClient = amapWebClient;
        this.weatherProperties = weatherProperties;
    }

    /**
     * 获取实时天气信息
     * 
     * @param adcode 城市编码
     * @return 实时天气信息
     */
    public Mono<WeatherInfo> getLiveWeather(String adcode) {
        logger.debug("获取实时天气信息: adcode={}", adcode);

        return amapWebClient.get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder
                            .path(LIVE_WEATHER_PATH)
                            .queryParam("key", weatherProperties.getAmap().getApiKey())
                            .queryParam("city", adcode)
                            .queryParam("extensions", "base") // base: 实时天气
                            .queryParam("output", "JSON")
                            .build();
                    logger.info("🌐 [高德API请求] URL: {}", uri);
                    return uri;
                })
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(rawResponse -> {
                    logger.info("📊 [高德API原始返回] adcode={}, 原始数据: {}", adcode, rawResponse);
                })
                .map(rawResponse -> {
                    try {
                        // 手动解析JSON以便更好地调试
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        WeatherInfo weatherInfo = mapper.readValue(rawResponse, WeatherInfo.class);
                        logger.info("🔍 [数据解析] adcode={}, 解析结果: status={}, info={}, lives={}", 
                                adcode, weatherInfo.getStatus(), weatherInfo.getInfo(), 
                                weatherInfo.getLives() != null ? weatherInfo.getLives().size() : 0);
                        
                        if (weatherInfo.getLives() != null && !weatherInfo.getLives().isEmpty()) {
                            WeatherInfo.LiveWeather live = weatherInfo.getLives().get(0);
                            logger.info("🌡️ [实时天气详情] 城市={}, 温度={}°C, 天气={}, 湿度={}%, 风向={}, 风力={}, 报告时间={}", 
                                    live.getCity(), live.getTemperature(), live.getWeather(), 
                                    live.getHumidity(), live.getWindDirection(), live.getWindPower(), live.getReportTime());
                        }
                        
                        return weatherInfo;
                    } catch (Exception e) {
                        logger.error("❌ [JSON解析失败] adcode={}, 原始数据: {}", adcode, rawResponse, e);
                        throw new RuntimeException("JSON解析失败", e);
                    }
                })
                .timeout(Duration.ofSeconds(weatherProperties.getAmap().getTimeout()))
                .retryWhen(Retry.backoff(weatherProperties.getAmap().getRetryCount(), Duration.ofMillis(500))
                        .filter(this::isRetryableException))
                .doOnSuccess(weather -> {
                    if (weather != null && weather.isSuccess()) {
                        logger.info("✅ [天气查询成功] adcode={}, 天气数据获取完成", adcode);
                    } else {
                        logger.warn("⚠️ [天气查询失败] adcode={}, status={}, info={}", 
                                adcode, weather != null ? weather.getStatus() : "null", 
                                weather != null ? weather.getInfo() : "null");
                    }
                })
                .doOnError(error -> logger.error("❌ [天气查询异常] adcode={}", adcode, error));
    }

    /**
     * 获取天气预报信息
     * 
     * @param adcode 城市编码
     * @return 天气预报信息
     */
    public Mono<WeatherInfo> getForecastWeather(String adcode) {
        logger.debug("获取天气预报信息: adcode={}", adcode);

        return amapWebClient.get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder
                            .path(FORECAST_WEATHER_PATH)
                            .queryParam("key", weatherProperties.getAmap().getApiKey())
                            .queryParam("city", adcode)
                            .queryParam("extensions", "all") // all: 预报天气
                            .queryParam("output", "JSON")
                            .build();
                    logger.info("🌐 [高德API预报请求] URL: {}", uri);
                    return uri;
                })
                .retrieve()
                .bodyToMono(String.class)
                .doOnNext(rawResponse -> {
                    logger.info("📊 [高德API预报原始返回] adcode={}, 原始数据: {}", adcode, rawResponse);
                })
                .map(rawResponse -> {
                    try {
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        WeatherInfo weatherInfo = mapper.readValue(rawResponse, WeatherInfo.class);
                        logger.info("🔍 [预报数据解析] adcode={}, 解析结果: status={}, info={}, forecasts={}", 
                                adcode, weatherInfo.getStatus(), weatherInfo.getInfo(), 
                                weatherInfo.getForecasts() != null ? weatherInfo.getForecasts().size() : 0);
                        
                        if (weatherInfo.getForecasts() != null && !weatherInfo.getForecasts().isEmpty()) {
                            WeatherInfo.ForecastWeather forecast = weatherInfo.getForecasts().get(0);
                            logger.info("📅 [预报天气详情] 城市={}, 预报数量={}, 报告时间={}", 
                                    forecast.getCity(), 
                                    forecast.getCasts() != null ? forecast.getCasts().size() : 0,
                                    forecast.getReportTime());
                        }
                        
                        return weatherInfo;
                    } catch (Exception e) {
                        logger.error("❌ [预报JSON解析失败] adcode={}, 原始数据: {}", adcode, rawResponse, e);
                        throw new RuntimeException("预报JSON解析失败", e);
                    }
                })
                .timeout(Duration.ofSeconds(weatherProperties.getAmap().getTimeout()))
                .retryWhen(Retry.backoff(weatherProperties.getAmap().getRetryCount(), Duration.ofMillis(500))
                        .filter(this::isRetryableException))
                .doOnSuccess(weather -> {
                    if (weather != null && weather.isSuccess()) {
                        logger.info("✅ [预报查询成功] adcode={}, 预报数据获取完成", adcode);
                    } else {
                        logger.warn("⚠️ [预报查询失败] adcode={}, status={}, info={}", 
                                adcode, weather != null ? weather.getStatus() : "null", 
                                weather != null ? weather.getInfo() : "null");
                    }
                })
                .doOnError(error -> logger.error("❌ [预报查询异常] adcode={}", adcode, error));
    }

    /**
     * 获取完整天气信息（实时+预报）
     * 
     * @param adcode 城市编码
     * @return 完整天气信息
     */
    public Mono<WeatherInfo> getCompleteWeather(String adcode) {
        logger.debug("获取完整天气信息: adcode={}", adcode);

        // 并行获取实时天气和预报天气
        Mono<WeatherInfo> liveWeatherMono = getLiveWeather(adcode);
        Mono<WeatherInfo> forecastWeatherMono = getForecastWeather(adcode);

        return Mono.zip(liveWeatherMono, forecastWeatherMono)
                .map(tuple -> {
                    WeatherInfo liveWeather = tuple.getT1();
                    WeatherInfo forecastWeather = tuple.getT2();
                    
                    // 合并数据，以实时天气为主体
                    WeatherInfo completeWeather = liveWeather;
                    if (forecastWeather != null && forecastWeather.isSuccess()) {
                        completeWeather.setForecasts(forecastWeather.getForecasts());
                    }
                    
                    return completeWeather;
                })
                .doOnSuccess(weather -> {
                    if (weather != null && weather.isSuccess()) {
                        logger.debug("成功获取完整天气信息: adcode={}", adcode);
                    }
                })
                .doOnError(error -> logger.error("获取完整天气信息异常: adcode={}", adcode, error));
    }

    /**
     * 批量获取多个城市的实时天气
     * 
     * @param adcodes 城市编码列表（最多20个）
     * @return 天气信息列表
     */
    public Mono<WeatherInfo> getBatchLiveWeather(String... adcodes) {
        if (adcodes == null || adcodes.length == 0) {
            return Mono.error(new IllegalArgumentException("城市编码不能为空"));
        }
        
        if (adcodes.length > 20) {
            return Mono.error(new IllegalArgumentException("批量查询最多支持20个城市"));
        }

        String cityParam = String.join("|", adcodes);
        logger.debug("批量获取实时天气信息: cities={}", cityParam);

        return amapWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path(LIVE_WEATHER_PATH)
                        .queryParam("key", weatherProperties.getAmap().getApiKey())
                        .queryParam("city", cityParam)
                        .queryParam("extensions", "base")
                        .queryParam("output", "JSON")
                        .build())
                .retrieve()
                .bodyToMono(WeatherInfo.class)
                .timeout(Duration.ofSeconds(weatherProperties.getAmap().getTimeout()))
                .retryWhen(Retry.backoff(weatherProperties.getAmap().getRetryCount(), Duration.ofMillis(500))
                        .filter(this::isRetryableException))
                .doOnSuccess(weather -> {
                    if (weather != null && weather.isSuccess()) {
                        logger.debug("成功批量获取实时天气: cities={}, count={}", 
                                cityParam, weather.getLives() != null ? weather.getLives().size() : 0);
                    } else {
                        logger.warn("批量获取实时天气失败: cities={}, response={}", cityParam, weather);
                    }
                })
                .doOnError(error -> logger.error("批量获取实时天气异常: cities={}", cityParam, error));
    }

    /**
     * 检查异常是否可重试
     */
    private boolean isRetryableException(Throwable throwable) {
        if (throwable instanceof WebClientResponseException) {
            WebClientResponseException ex = (WebClientResponseException) throwable;
            int statusCode = ex.getStatusCode().value();
            
            // 5xx服务器错误和429限流错误可重试
            return statusCode >= 500 || statusCode == 429;
        }
        
        // 网络超时等异常可重试
        return throwable instanceof java.net.SocketTimeoutException ||
               throwable instanceof java.util.concurrent.TimeoutException ||
               throwable.getCause() instanceof java.net.ConnectException;
    }

    /**
     * 验证API密钥是否有效
     */
    public Mono<Boolean> validateApiKey() {
        logger.debug("验证高德地图API密钥");

        // 使用北京的adcode测试API
        return getLiveWeather("110000")
                .map(weather -> weather != null && weather.isSuccess())
                .onErrorReturn(false)
                .doOnSuccess(valid -> {
                    if (valid) {
                        logger.info("高德地图API密钥验证成功");
                    } else {
                        logger.warn("高德地图API密钥验证失败");
                    }
                });
    }
}