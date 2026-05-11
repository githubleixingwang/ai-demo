package com.ai.demo.feign.decoder;

/**
 * Feign 调用业务异常。
 */
public class FeignBizException extends RuntimeException {

    private final int status;

    public FeignBizException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
