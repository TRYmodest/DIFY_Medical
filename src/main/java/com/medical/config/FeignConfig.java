package com.medical.config;

import feign.Logger;
import feign.Request;
import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Feign客户端配置
 */
@Configuration
public class FeignConfig {

    /**
     * 超时配置（Dify API可能耗时较长，设置120秒超时）
     */
    @Bean
    public Request.Options feignOptions() {
        return new Request.Options(
                5000,  // 连接超时：5秒（5000毫秒）
                120000  // 读取超时：120秒（120000毫秒）
        );
    }

    /**
     * 重试配置（失败不重试，避免重复调用产生额外费用）
     */
    @Bean
    public Retryer feignRetryer() {
        return Retryer.NEVER_RETRY;
    }

    /**
     * 日志级别（开发环境用FULL，生产环境用NONE）
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL; // FULL：打印请求/响应头、body、状态码
    }
}