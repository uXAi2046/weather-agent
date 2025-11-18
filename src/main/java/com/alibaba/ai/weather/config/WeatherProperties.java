package com.alibaba.ai.weather.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Weather Agent Configuration Properties
 * 
 * 天气查询Agent的配置属性类，包含高德地图API、城市数据、缓存等配置
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
@ConfigurationProperties(prefix = "weather")
@Validated
public class WeatherProperties {

    /**
     * 高德地图API配置
     */
    @Valid
    @NotNull
    private AmapProperties amap = new AmapProperties();

    /**
     * 城市数据配置
     */
    @Valid
    @NotNull
    private CityProperties city = new CityProperties();

    /**
     * 缓存配置
     */
    @Valid
    @NotNull
    private CacheProperties cache = new CacheProperties();

    /**
     * AI配置
     */
    @Valid
    @NotNull
    private AiConfig ai = new AiConfig();

    // Getters and Setters
    public AmapProperties getAmap() {
        return amap;
    }

    public void setAmap(AmapProperties amap) {
        this.amap = amap;
    }

    public CityProperties getCity() {
        return city;
    }

    public void setCity(CityProperties city) {
        this.city = city;
    }

    public CacheProperties getCache() {
        return cache;
    }

    public void setCache(CacheProperties cache) {
        this.cache = cache;
    }

    public AiConfig getAi() {
        return ai;
    }

    public void setAi(AiConfig ai) {
        this.ai = ai;
    }

    /**
     * 高德地图API配置
     */
    public static class AmapProperties {
        /**
         * API密钥
         */
        @NotBlank(message = "高德地图API Key不能为空")
        private String apiKey = "${AMAP_API_KEY:your-amap-api-key}";

        /**
         * API基础URL
         */
        @NotBlank(message = "高德地图API基础URL不能为空")
        private String baseUrl = "https://restapi.amap.com/v3/weather";

        /**
         * 请求超时时间(秒)
         */
        @Positive(message = "超时时间必须为正数")
        private int timeout = 10;

        /**
         * 重试次数
         */
        @Positive(message = "重试次数必须为正数")
        private int retryCount = 3;

        // Getters and Setters
        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public int getRetryCount() {
            return retryCount;
        }

        public void setRetryCount(int retryCount) {
            this.retryCount = retryCount;
        }
    }

    /**
     * 城市数据配置
     */
    public static class CityProperties {
        /**
         * 城市数据文件路径
         */
        @NotBlank(message = "城市数据文件路径不能为空")
        private String dataFile = "classpath:data/AMap_adcode_citycode.xlsx";

        /**
         * 缓存配置
         */
        @Valid
        @NotNull
        private CityCache cache = new CityCache();

        // Getters and Setters
        public String getDataFile() {
            return dataFile;
        }

        public void setDataFile(String dataFile) {
            this.dataFile = dataFile;
        }

        public CityCache getCache() {
            return cache;
        }

        public void setCache(CityCache cache) {
            this.cache = cache;
        }

        /**
         * 城市数据缓存配置
         */
        public static class CityCache {
            /**
             * 缓存大小
             */
            @Positive(message = "缓存大小必须为正数")
            private int maxSize = 10000;

            /**
             * 缓存过期时间(分钟)
             */
            @Positive(message = "缓存过期时间必须为正数")
            private int expireMinutes = 60;

            // Getters and Setters
            public int getMaxSize() {
                return maxSize;
            }

            public void setMaxSize(int maxSize) {
                this.maxSize = maxSize;
            }

            public int getExpireMinutes() {
                return expireMinutes;
            }

            public void setExpireMinutes(int expireMinutes) {
                this.expireMinutes = expireMinutes;
            }
        }
    }

    /**
     * 天气数据缓存配置
     */
    public static class CacheProperties {
        /**
         * 天气数据缓存时间(分钟)
         */
        @Positive(message = "天气数据缓存时间必须为正数")
        private int weatherExpireMinutes = 5;

        /**
         * 缓存大小
         */
        @Positive(message = "缓存大小必须为正数")
        private int maxSize = 1000;

        // Getters and Setters
        public int getWeatherExpireMinutes() {
            return weatherExpireMinutes;
        }

        public void setWeatherExpireMinutes(int weatherExpireMinutes) {
            this.weatherExpireMinutes = weatherExpireMinutes;
        }

        public int getMaxSize() {
            return maxSize;
        }

        public void setMaxSize(int maxSize) {
            this.maxSize = maxSize;
        }
    }

    /**
     * AI配置
     */
    public static class AiConfig {
        /**
         * AI提供商 (dashscope, openai)
         */
        private String provider = "dashscope";

        /**
         * DashScope配置
         */
        private DashScopeConfig dashscope = new DashScopeConfig();

        /**
         * OpenAI配置
         */
        private OpenAiConfig openai = new OpenAiConfig();

        // Getters and Setters
        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public DashScopeConfig getDashscope() {
            return dashscope;
        }

        public void setDashscope(DashScopeConfig dashscope) {
            this.dashscope = dashscope;
        }

        public OpenAiConfig getOpenai() {
            return openai;
        }

        public void setOpenai(OpenAiConfig openai) {
            this.openai = openai;
        }
    }

    /**
     * DashScope配置
     */
    public static class DashScopeConfig {
        /**
         * API密钥
         */
        private String apiKey = "${DASHSCOPE_API_KEY:}";

        /**
         * 模型名称
         */
        private String modelName = "qwen-plus";

        /**
         * 温度参数
         */
        private Float temperature = 0.7f;

        /**
         * 最大令牌数
         */
        private Integer maxTokens = 2000;

        /**
         * 请求超时时间（秒）
         */
        private int timeout = 30;

        // Getters and Setters
        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModelName() {
            return modelName;
        }

        public void setModelName(String modelName) {
            this.modelName = modelName;
        }

        public Float getTemperature() {
            return temperature;
        }

        public void setTemperature(Float temperature) {
            this.temperature = temperature;
        }

        public Integer getMaxTokens() {
            return maxTokens;
        }

        public void setMaxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }
    }

    /**
     * OpenAI配置
     */
    public static class OpenAiConfig {
        /**
         * API密钥
         */
        private String apiKey = "${OPENAI_API_KEY:}";

        /**
         * 模型名称
         */
        private String modelName = "gpt-3.5-turbo";

        /**
         * 温度参数
         */
        private Float temperature = 0.7f;

        /**
         * 最大令牌数
         */
        private Integer maxTokens = 2000;

        /**
         * 请求超时时间（秒）
         */
        private int timeout = 30;

        /**
         * API基础URL
         */
        private String baseUrl = "https://api.openai.com";

        // Getters and Setters
        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModelName() {
            return modelName;
        }

        public void setModelName(String modelName) {
            this.modelName = modelName;
        }

        public Float getTemperature() {
            return temperature;
        }

        public void setTemperature(Float temperature) {
            this.temperature = temperature;
        }

        public Integer getMaxTokens() {
            return maxTokens;
        }

        public void setMaxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }
}