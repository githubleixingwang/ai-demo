package com.ai.demo.common.redis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;

import java.util.*;

/**
 * 根据 {@code app.redis.enabled} 开关动态排除 Redis 相关自动配置。
 * <p>
 * 当 {@code app.redis.enabled=false} 时，自动将 Spring Boot 自带的
 * {@code RedisAutoConfiguration} 以及 Redisson 的
 * {@code RedissonAutoConfigurationV2} 加入 {@code spring.autoconfigure.exclude}
 * 列表，避免启动时尝试连接 Redis 导致报错。
 * <p>
 * 该处理器在 Environment 准备好后、自动配置执行前触发，通过
 * {@code META-INF/spring/org.springframework.boot.env.EnvironmentPostProcessor.imports} 注册。
 *
 * @see org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration
 * @see org.redisson.spring.starter.RedissonAutoConfigurationV2
 */
public class RedisAutoConfigExclusionPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    private static final String REDIS_ENABLED_KEY = "app.redis.enabled";
    private static final String AUTOCONFIGURE_EXCLUDE_KEY = "spring.autoconfigure.exclude";

    private static final List<String> REDIS_AUTO_CONFIG_CLASSES = Arrays.asList(
            "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration",
            "org.redisson.spring.starter.RedissonAutoConfigurationV2"
    );

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Boolean redisEnabled = environment.getProperty(REDIS_ENABLED_KEY, Boolean.class, Boolean.TRUE);
        if (Boolean.TRUE.equals(redisEnabled)) {
            return;
        }

        String existingExcludes = environment.getProperty(AUTOCONFIGURE_EXCLUDE_KEY);
        Set<String> excludeClasses = new LinkedHashSet<>();

        if (existingExcludes != null && !existingExcludes.isEmpty()) {
            Arrays.stream(existingExcludes.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(excludeClasses::add);
        }

        excludeClasses.addAll(REDIS_AUTO_CONFIG_CLASSES);

        MutablePropertySources propertySources = environment.getPropertySources();
        Map<String, Object> properties = new HashMap<>();
        properties.put(AUTOCONFIGURE_EXCLUDE_KEY, String.join(",", excludeClasses));

        PropertySource<?> propertySource = new MapPropertySource("redisAutoConfigExclusion", properties);
        propertySources.addFirst(propertySource);
    }
}
