package com.ai.demo.common.exception;

/**
 * 业务异常。
 * <p>
 * 用于表示业务逻辑层面的错误（如参数校验失败、业务规则不满足等），
 * 区别于系统异常（如空指针、数据库连接失败）。
 */
public class BizException extends RuntimeException {

    private final String errorCode;

    public BizException(String errorMessage) {
        super(errorMessage);
        this.errorCode = null;
    }

    public BizException(String errorCode, String errorMessage) {
        super(errorMessage);
        this.errorCode = errorCode;
    }

    public BizException(String errorCode, String errorMessage, Throwable cause) {
        super(errorMessage, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
