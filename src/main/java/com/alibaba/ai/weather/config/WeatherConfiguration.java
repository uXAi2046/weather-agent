package com.alibaba.ai.weather.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Weather Agent Configuration
 * 
 * 天气查询Agent的配置类，负责创建和配置各种Bean
 * 
 * @author Spring AI Weather Agent
 * @version 1.0.0
 */
@Configuration
@EnableConfigurationProperties(WeatherProperties.class)
public class WeatherConfiguration {

    private final WeatherProperties weatherProperties;

    public WeatherConfiguration(WeatherProperties weatherProperties) {
        this.weatherProperties = weatherProperties;
    }

    /**
     * 创建用于高德地图API调用的WebClient
     * 
     * @return 配置好的WebClient实例
     */
    @Bean("amapWebClient")
    public WebClient amapWebClient() {
        // 配置HttpClient，添加超时和连接设置
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, weatherProperties.getAmap().getTimeout() * 1000)
                .responseTimeout(Duration.ofSeconds(weatherProperties.getAmap().getTimeout()))
                .doOnConnected(conn -> 
                    conn.addHandlerLast(new ReadTimeoutHandler(weatherProperties.getAmap().getTimeout(), TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(weatherProperties.getAmap().getTimeout(), TimeUnit.SECONDS)));

        return WebClient.builder()
                .baseUrl(weatherProperties.getAmap().getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024)) // 1MB
                .build();
    }

    /**
     * 创建通用的WebClient
     * 
     * @return 通用WebClient实例
     */
    @Bean("defaultWebClient")
    public WebClient defaultWebClient() {
        return WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024)) // 1MB
                .build();
    }
}