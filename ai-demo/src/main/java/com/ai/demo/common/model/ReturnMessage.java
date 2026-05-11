package com.ai.demo.common.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.slf4j.MDC;

import java.util.UUID;

/**
 * 统一返回体包装类。
 * <p>
 * 所有 Controller 接口统一返回该结构，包含：
 * <ul>
 *   <li>state — 状态（OK / ERROR）</li>
 *   <li>body — 业务数据（泛型）</li>
 *   <li>errorCode — 错误码</li>
 *   <li>errorParams — 错误参数</li>
 *   <li>errorMessage — 错误提示</li>
 *   <li>requestId — 请求追踪ID（自动从 MDC 获取）</li>
 * </ul>
 *
 * @param <T> 业务数据类型
 */
public class ReturnMessage<T> {

    private ReturnState state;

    private T body;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String errorCode;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String[] errorParams;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private String errorMessage;

    private String requestId;

    public ReturnMessage() {
        String mdcRequestId = MDC.get("requestId");
        this.requestId = (mdcRequestId != null && !mdcRequestId.isBlank())
                ? mdcRequestId
                : UUID.randomUUID().toString().replace("-", "");
    }

    public ReturnMessage(ReturnState state) {
        this();
        this.state = state;
    }

    public ReturnMessage(ReturnState state, T body) {
        this();
        this.state = state;
        if (ReturnState.OK != state) {
            this.errorCode = (String) body;
        } else {
            this.body = body;
        }
    }

    public ReturnMessage(ReturnState state, String errorCode, String... errorParams) {
        this();
        this.state = state;
        this.errorCode = errorCode;
        this.errorParams = errorParams;
    }

    // ====== getter / setter ======

    public ReturnState getState() {
        return state;
    }

    public void setState(ReturnState state) {
        this.state = state;
    }

    public T getBody() {
        return body;
    }

    public void setBody(T body) {
        this.body = body;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String[] getErrorParams() {
        return errorParams;
    }

    public void setErrorParams(String[] errorParams) {
        this.errorParams = errorParams;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    // ====== 静态工厂方法 ======

    /**
     * 成功返回（无数据）
     */
    public static ReturnMessage<Void> success() {
        ReturnMessage<Void> result = new ReturnMessage<>();
        result.setState(ReturnState.OK);
        return result;
    }

    /**
     * 成功返回（有数据）
     */
    public static <T> ReturnMessage<T> success(T body) {
        ReturnMessage<T> result = new ReturnMessage<>();
        result.setState(ReturnState.OK);
        result.setBody(body);
        return result;
    }

    /**
     * 失败返回（默认错误）
     */
    public static ReturnMessage<Void> fail() {
        ReturnMessage<Void> result = new ReturnMessage<>();
        result.setState(ReturnState.ERROR);
        return result;
    }

    /**
     * 失败返回（仅错误提示）
     */
    public static ReturnMessage<Void> fail(String errorMessage) {
        ReturnMessage<Void> result = new ReturnMessage<>();
        result.setState(ReturnState.ERROR);
        result.setErrorMessage(errorMessage);
        return result;
    }

    /**
     * 失败返回（错误码 + 错误提示）
     */
    public static ReturnMessage<Void> fail(String errorCode, String errorMessage) {
        ReturnMessage<Void> result = new ReturnMessage<>();
        result.setState(ReturnState.ERROR);
        result.setErrorCode(errorCode);
        result.setErrorMessage(errorMessage);
        return result;
    }

    /**
     * 失败返回（错误码 + 错误提示 + 错误参数）
     */
    public static ReturnMessage<Void> fail(String errorCode, String errorMessage, String... errorParams) {
        ReturnMessage<Void> result = new ReturnMessage<>();
        result.setState(ReturnState.ERROR);
        result.setErrorCode(errorCode);
        result.setErrorMessage(errorMessage);
        result.setErrorParams(errorParams);
        return result;
    }
}
