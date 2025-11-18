package com.alibaba.ai.weather.service;

import com.alibaba.ai.weather.client.AmapWeatherClient;
import com.alibaba.ai.weather.model.City;
import com.alibaba.ai.weather.model.WeatherInfo;
import com.alibaba.ai.weather.service.CityMatcherService.CityMatchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Weather API Service
 * 
 * 天气API服务，提供统一的天气查询接口，整合城市匹配和天气数据获取
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
@Service
public class WeatherApiService {

    private static final Logger logger = LoggerFactory.getLogger(WeatherApiService.class);

    private final AmapWeatherClient amapWeatherClient;
    private final CityDataService cityDataService;
    private final CityMatcherService cityMatcherService;

    public WeatherApiService(AmapWeatherClient amapWeatherClient, 
                           CityDataService cityDataService,
                           CityMatcherService cityMatcherService) {
        this.amapWeatherClient = amapWeatherClient;
        this.cityDataService = cityDataService;
        this.cityMatcherService = cityMatcherService;
    }

    /**
     * 根据城市名称获取实时天气
     * 
     * @param cityName 城市名称
     * @return 实时天气信息
     */
    public Mono<WeatherQueryResult> getLiveWeatherByCityName(String cityName) {
        logger.debug("根据城市名称获取实时天气: cityName={}", cityName);

        return findCityByName(cityName)
                .flatMap(result -> {
                    if (result.isSuccess()) {
                        City city = result.getCity();
                        return amapWeatherClient.getLiveWeather(city.getAdcode())
                                .map(weather -> {
                                    weather.setQueryCity(city);
                                    return WeatherQueryResult.success(weather, city, result.getMatchResult());
                                });
                    } else {
                        return Mono.just(result);
                    }
                })
                .doOnSuccess(result -> {
                    if (result.isSuccess()) {
                        logger.debug("成功获取实时天气: cityName={}, city={}", 
                                cityName, result.getCity().getCityName());
                    } else {
                        logger.warn("获取实时天气失败: cityName={}, error={}", cityName, result.getErrorMessage());
                    }
                })
                .doOnError(error -> logger.error("获取实时天气异常: cityName={}", cityName, error));
    }

    /**
     * 根据城市名称获取天气预报
     * 
     * @param cityName 城市名称
     * @return 天气预报信息
     */
    public Mono<WeatherQueryResult> getForecastWeatherByCityName(String cityName) {
        logger.debug("根据城市名称获取天气预报: cityName={}", cityName);

        return findCityByName(cityName)
                .flatMap(result -> {
                    if (result.isSuccess()) {
                        City city = result.getCity();
                        return amapWeatherClient.getForecastWeather(city.getAdcode())
                                .map(weather -> {
                                    weather.setQueryCity(city);
                                    return WeatherQueryResult.success(weather, city, result.getMatchResult());
                                });
                    } else {
                        return Mono.just(result);
                    }
                })
                .doOnSuccess(result -> {
                    if (result.isSuccess()) {
                        logger.debug("成功获取天气预报: cityName={}, city={}", 
                                cityName, result.getCity().getCityName());
                    } else {
                        logger.warn("获取天气预报失败: cityName={}, error={}", cityName, result.getErrorMessage());
                    }
                })
                .doOnError(error -> logger.error("获取天气预报异常: cityName={}", cityName, error));
    }

    /**
     * 根据城市名称获取完整天气信息（实时+预报）
     * 
     * @param cityName 城市名称
     * @return 完整天气信息
     */
    @Cacheable(value = "weather", key = "#cityName", unless = "#result.isSuccess() == false")
    public Mono<WeatherQueryResult> getCompleteWeatherByCityName(String cityName) {
        logger.debug("根据城市名称获取完整天气信息: cityName={}", cityName);

        return findCityByName(cityName)
                .flatMap(result -> {
                    if (result.isSuccess()) {
                        City city = result.getCity();
                        return amapWeatherClient.getCompleteWeather(city.getAdcode())
                                .map(weather -> {
                                    weather.setQueryCity(city);
                                    return WeatherQueryResult.success(weather, city, result.getMatchResult());
                                });
                    } else {
                        return Mono.just(result);
                    }
                })
                .doOnSuccess(result -> {
                    if (result.isSuccess()) {
                        logger.debug("成功获取完整天气信息: cityName={}, city={}", 
                                cityName, result.getCity().getCityName());
                    } else {
                        logger.warn("获取完整天气信息失败: cityName={}, error={}", cityName, result.getErrorMessage());
                    }
                })
                .doOnError(error -> logger.error("获取完整天气信息异常: cityName={}", cityName, error));
    }

    /**
     * 根据城市编码获取实时天气
     * 
     * @param adcode 城市编码
     * @return 实时天气信息
     */
    public Mono<WeatherQueryResult> getLiveWeatherByAdcode(String adcode) {
        logger.debug("根据城市编码获取实时天气: adcode={}", adcode);

        City city = cityDataService.getCityByAdcode(adcode);
        if (city == null) {
            return Mono.just(WeatherQueryResult.cityNotFound("未找到城市编码: " + adcode));
        }

        return amapWeatherClient.getLiveWeather(adcode)
                .map(weather -> {
                    weather.setQueryCity(city);
                    return WeatherQueryResult.success(weather, city, null);
                })
                .doOnSuccess(result -> {
                    if (result.isSuccess()) {
                        logger.debug("成功获取实时天气: adcode={}, city={}", adcode, city.getCityName());
                    }
                })
                .doOnError(error -> logger.error("获取实时天气异常: adcode={}", adcode, error));
    }

    /**
     * 搜索城市
     * 
     * @param keyword 搜索关键词
     * @return 城市匹配结果列表
     */
    public List<CityMatchResult> searchCities(String keyword) {
        logger.debug("搜索城市: keyword={}", keyword);
        
        List<CityMatchResult> results = cityMatcherService.matchCities(keyword);
        logger.debug("城市搜索结果: keyword={}, count={}", keyword, results.size());
        
        return results;
    }

    /**
     * 批量获取多个城市的天气信息
     * 
     * @param cityNames 城市名称列表
     * @return 天气信息列表
     */
    public Mono<List<WeatherQueryResult>> getBatchWeather(List<String> cityNames) {
        logger.debug("批量获取天气信息: cities={}", cityNames);

        if (cityNames == null || cityNames.isEmpty()) {
            return Mono.just(List.of());
        }

        if (cityNames.size() > 10) {
            return Mono.error(new IllegalArgumentException("批量查询最多支持10个城市"));
        }

        // 并行查询所有城市的天气
        List<Mono<WeatherQueryResult>> weatherMonos = cityNames.stream()
                .map(this::getLiveWeatherByCityName)
                .toList();

        return Mono.zip(weatherMonos, results -> {
            List<WeatherQueryResult> weatherResults = new java.util.ArrayList<>();
            for (Object result : results) {
                weatherResults.add((WeatherQueryResult) result);
            }
            return weatherResults;
        });
    }

    /**
     * 根据城市名称查找城市
     */
    private Mono<WeatherQueryResult> findCityByName(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return Mono.just(WeatherQueryResult.invalidInput("城市名称不能为空"));
        }

        CityMatchResult matchResult = cityMatcherService.getBestMatch(cityName.trim());
        if (matchResult == null) {
            return Mono.just(WeatherQueryResult.cityNotFound("未找到匹配的城市: " + cityName));
        }

        return Mono.just(WeatherQueryResult.success(null, matchResult.getCity(), matchResult));
    }

    /**
     * 天气查询结果
     */
    public static class WeatherQueryResult {
        private final boolean success;
        private final WeatherInfo weatherInfo;
        private final City city;
        private final CityMatchResult matchResult;
        private final String errorMessage;
        private final ErrorType errorType;

        private WeatherQueryResult(boolean success, WeatherInfo weatherInfo, City city, 
                                 CityMatchResult matchResult, String errorMessage, ErrorType errorType) {
            this.success = success;
            this.weatherInfo = weatherInfo;
            this.city = city;
            this.matchResult = matchResult;
            this.errorMessage = errorMessage;
            this.errorType = errorType;
        }

        public static WeatherQueryResult success(WeatherInfo weatherInfo, City city, CityMatchResult matchResult) {
            return new WeatherQueryResult(true, weatherInfo, city, matchResult, null, null);
        }

        public static WeatherQueryResult cityNotFound(String message) {
            return new WeatherQueryResult(false, null, null, null, message, ErrorType.CITY_NOT_FOUND);
        }

        public static WeatherQueryResult invalidInput(String message) {
            return new WeatherQueryResult(false, null, null, null, message, ErrorType.INVALID_INPUT);
        }

        public static WeatherQueryResult apiError(String message) {
            return new WeatherQueryResult(false, null, null, null, message, ErrorType.API_ERROR);
        }

        // Getters
        public boolean isSuccess() {
            return success;
        }

        public WeatherInfo getWeatherInfo() {
            return weatherInfo;
        }

        public City getCity() {
            return city;
        }

        public CityMatchResult getMatchResult() {
            return matchResult;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public ErrorType getErrorType() {
            return errorType;
        }

        @Override
        public String toString() {
            return "WeatherQueryResult{" +
                    "success=" + success +
                    ", city=" + (city != null ? city.getCityName() : null) +
                    ", errorMessage='" + errorMessage + '\'' +
                    ", errorType=" + errorType +
                    '}';
        }

        public enum ErrorType {
            CITY_NOT_FOUND,    // 城市未找到
            INVALID_INPUT,     // 输入无效
            API_ERROR          // API错误
        }
    }
}