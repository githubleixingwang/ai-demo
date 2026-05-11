package com.ai.demo.feign.config;

import com.ai.demo.feign.decoder.CustomFeignDecoder;
import com.ai.demo.feign.decoder.FeignErrorDecoder;
import com.ai.demo.feign.interceptor.FeignRequestInterceptor;
import feign.Logger;
import feign.Retryer;
import feign.codec.Decoder;
import feign.codec.Encoder;
import feign.codec.ErrorDecoder;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.context.annotation.Bean;

/**
 * Feign 客户端自定义配置类。
 * <p>
 * 配置项包括：
 * <ul>
 *   <li>Encoder / Decoder — 基于 Spring HttpMessageConverters（Jackson）</li>
 *   <li>ErrorDecoder — 自定义异常转换</li>
 *   <li>RequestInterceptor — 透传 requestId、设置 Content-Type 等</li>
 *   <li>Logger.Level — Feign 日志级别</li>
 * </ul>
 * <p>
 * 通过 {@code @FeignClient(configuration = FeignConfig.class)} 显式引用，
 * 不影响其他 Feign 客户端。
 */
public class FeignConfig {

    private final ObjectFactory<HttpMessageConverters> messageConverters;

    public FeignConfig(ObjectFactory<HttpMessageConverters> messageConverters) {
        this.messageConverters = messageConverters;
    }

    /**
     * 编码器：基于 Spring HttpMessageConverters，默认使用 Jackson
     */
    @Bean
    public Encoder feignEncoder() {
        return new SpringEncoder(messageConverters);
    }

    /**
     * 解码器：自定义 Jackson Decoder，不依赖 Spring HttpMessageConverters
     * <p>
     * 独立控制反序列化行为：忽略未知字段、统一日期格式、时区等
     */
    @Bean
    public Decoder feignDecoder() {
        return new CustomFeignDecoder();
    }

    /**
     * 错误解码器：将 HTTP 错误响应转换为业务异常
     */
    @Bean
    public ErrorDecoder feignErrorDecoder() {
        return new FeignErrorDecoder();
    }

    /**
     * 请求拦截器：透传 MDC 中的 requestId、设置通用请求头等
     */
    @Bean
    public feign.RequestInterceptor feignRequestInterceptor() {
        return new FeignRequestInterceptor();
    }

    /**
     * Feign 日志级别：记录请求方法、URL、响应状态码及执行时间
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.BASIC;
    }

    /**
     * 重试策略：连接失败或特定异常时自动重试。
     * <p>
     * 参数说明：
     * <ul>
     *   <li>period = 1000 — 初始重试间隔 1 秒</li>
     *   <li>maxPeriod = 5000 — 最大重试间隔 5 秒（按指数退避计算后不超过此值）</li>
     *   <li>maxAttempts = 3 — 最多尝试 3 次（含首次请求）</li>
     * </ul>
     */
    @Bean
    public Retryer feignRetryer() {
        return new Retryer.Default(1000, 5000, 3);
    }
}
