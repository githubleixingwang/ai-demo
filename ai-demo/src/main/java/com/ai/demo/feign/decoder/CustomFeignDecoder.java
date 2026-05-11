package com.ai.demo.feign.decoder;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import feign.FeignException;
import feign.Response;
import feign.codec.Decoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.TimeZone;

/**
 * 自定义 Feign Decoder，基于 Jackson ObjectMapper。
 * <p>
 * 与 Spring Boot 默认 Jackson 配置保持一致：
 * <ul>
 *   <li>忽略未知字段（ignore unknown properties）</li>
 *   <li>日期格式：yyyy-MM-dd HH:mm:ss</li>
 *   <li>时区：GMT+8</li>
 *   <li>不序列化 null 值（non_null）</li>
 * </ul>
 * <p>
 * 不依赖 Spring 的 HttpMessageConverters，完全独立控制反序列化行为。
 */
public class CustomFeignDecoder implements Decoder {

    private static final Logger log = LoggerFactory.getLogger(CustomFeignDecoder.class);

    private final ObjectMapper objectMapper;

    public CustomFeignDecoder() {
        this.objectMapper = new ObjectMapper();
        // 忽略未知字段，防止下游接口新增字段导致反序列化失败
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 日期格式
        this.objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        // 时区
        this.objectMapper.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        // 不序列化 null 值
        this.objectMapper.setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
        // 禁用日期写入为时间戳
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public Object decode(Response response, Type type) throws FeignException, IOException {
        if (response.body() == null) {
            return null;
        }

        Reader reader = response.body().asReader(response.charset());
        try {
            return objectMapper.readValue(reader, objectMapper.constructType(type));
        } catch (IOException e) {
            log.error("[Feign自定义解码失败] type={}, status={}, reason={}", type, response.status(), e.getMessage());
            throw new FeignBizException(response.status(), "Feign响应解码失败: " + e.getMessage());
        }
    }
}
