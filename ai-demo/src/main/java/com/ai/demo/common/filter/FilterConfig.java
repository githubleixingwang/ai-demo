package com.ai.demo.common.filter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * 过滤器统一配置类。
 * <p>
 * 通过 {@link FilterRegistrationBean} 显式注册过滤器，
 * 便于集中管理过滤器的顺序、拦截路径、初始化参数等。
 */
@Configuration
public class FilterConfig {

    /**
     * 注册请求ID过滤器，最高优先级执行。
     * <p>
     * 作用：为每个请求生成/透传唯一 requestId，写入 MDC 和响应头，
     * 实现全链路日志追踪。
     */
    @Bean
    public FilterRegistrationBean<RequestIdFilter> requestIdFilterRegistration() {
        FilterRegistrationBean<RequestIdFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RequestIdFilter());
        registration.addUrlPatterns("/*");
        registration.setName("requestIdFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
