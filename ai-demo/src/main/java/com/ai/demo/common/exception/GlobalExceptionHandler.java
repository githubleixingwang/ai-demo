package com.ai.demo.common.exception;

import com.ai.demo.common.model.ReturnMessage;
import com.ai.demo.feign.decoder.FeignBizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器。
 * <p>
 * 捕获 Controller 层抛出的各类异常，统一包装为 {@link ReturnMessage} 返回，
 * 确保前端始终接收到结构一致的响应体。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ========== 业务异常 ==========

    @ExceptionHandler(BizException.class)
    @ResponseStatus(HttpStatus.OK)
    public ReturnMessage<Void> handleBizException(BizException e, HttpServletRequest request) {
        log.warn("[业务异常] uri={}, errorCode={}, errorMessage={}",
                request.getRequestURI(), e.getErrorCode(), e.getMessage());
        return ReturnMessage.fail(e.getErrorCode(), e.getMessage());
    }

    // ========== Feign 调用异常 ==========

    @ExceptionHandler(FeignBizException.class)
    @ResponseStatus(HttpStatus.OK)
    public ReturnMessage<Void> handleFeignBizException(FeignBizException e, HttpServletRequest request) {
        log.error("[Feign调用异常] uri={}, status={}, errorMessage={}",
                request.getRequestURI(), e.getStatus(), e.getMessage());
        return ReturnMessage.fail("FEIGN_ERROR", "下游服务调用失败: " + e.getMessage());
    }

    // ========== 参数校验异常 ==========

    /**
     * {@code @RequestBody} 参数校验失败（JSON 请求体）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public ReturnMessage<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("[参数校验失败] uri={}, message={}", request.getRequestURI(), message);
        return ReturnMessage.fail("PARAM_INVALID", "参数校验失败: " + message);
    }

    /**
     * {@code @RequestParam} / {@code @PathVariable} 参数校验失败
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.OK)
    public ReturnMessage<Void> handleConstraintViolation(ConstraintViolationException e, HttpServletRequest request) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        log.warn("[参数校验失败] uri={}, message={}", request.getRequestURI(), message);
        return ReturnMessage.fail("PARAM_INVALID", "参数校验失败: " + message);
    }

    /**
     * 表单绑定异常
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.OK)
    public ReturnMessage<Void> handleBindException(BindException e, HttpServletRequest request) {
        String message = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("[参数绑定失败] uri={}, message={}", request.getRequestURI(), message);
        return ReturnMessage.fail("PARAM_INVALID", "参数绑定失败: " + message);
    }

    /**
     * 缺少必要请求参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.OK)
    public ReturnMessage<Void> handleMissingParam(MissingServletRequestParameterException e, HttpServletRequest request) {
        log.warn("[缺少参数] uri={}, paramName={}", request.getRequestURI(), e.getParameterName());
        return ReturnMessage.fail("PARAM_MISSING", "缺少必要参数: " + e.getParameterName());
    }

    // ========== 系统异常 ==========

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void handleNoResourceFound(NoResourceFoundException e, HttpServletRequest request) {
        // 浏览器自动请求 favicon.ico 等静态资源时触发，无需记录为系统异常
        log.debug("[静态资源未找到] uri={}", request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    public ReturnMessage<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("[系统异常] uri={}, error={}", request.getRequestURI(), e.getMessage(), e);
        return ReturnMessage.fail("SYSTEM_ERROR", "系统繁忙，请稍后重试");
    }
}
