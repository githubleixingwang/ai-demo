package com.ai.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 示例业务层：包含重试能力
 */
@Service
public class DemoService {

    private static final Logger log = LoggerFactory.getLogger(DemoService.class);

    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public Map<String, Object> hello(String name) {
        log.info("处理 hello 业务, name={}", name);
        Map<String, Object> result = new HashMap<>();
        result.put("data", "Hello, " + name + "!");
        return result;
    }

    public Map<String, Object> echo(Map<String, Object> body) {
        log.info("处理 echo 业务");
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", body);
        result.put("timestamp", LocalDateTime.now().toString());
        return result;
    }
}
