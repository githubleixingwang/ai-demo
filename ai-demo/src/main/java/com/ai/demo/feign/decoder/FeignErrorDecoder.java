package com.ai.demo.feign.decoder;

import feign.Response;
import feign.codec.ErrorDecoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Feign 自定义错误解码器。
 * <p>
 * 将 HTTP 非 2xx 响应统一转换为 {@link FeignBizException}，
 * 便于上层业务通过全局异常处理器统一处理。
 */
public class FeignErrorDecoder implements ErrorDecoder {

    private static final Logger log = LoggerFactory.getLogger(FeignErrorDecoder.class);

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        String requestId = MDC.get("requestId");

        log.error("[Feign调用失败] methodKey={}, status={}, requestId={}", methodKey, status, requestId);

        return new FeignBizException(status, "Feign调用失败，HTTP状态码: " + status);
    }
}
