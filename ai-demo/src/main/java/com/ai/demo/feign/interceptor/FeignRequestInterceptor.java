package com.ai.demo.feign.interceptor;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;

/**
 * Feign 请求拦截器。
 * <p>
 * 作用：
 * <ul>
 *   <li>从 MDC 中取出当前线程的 requestId，透传到下游服务的请求头中</li>
 *   <li>设置默认 Content-Type 为 application/json</li>
 * </ul>
 */
public class FeignRequestInterceptor implements RequestInterceptor {

    private static final String REQUEST_ID_HEADER = "requestId";

    @Override
    public void apply(RequestTemplate template) {
        String requestId = MDC.get(REQUEST_ID_HEADER);
        if (requestId != null && !requestId.isEmpty()) {
            template.header(REQUEST_ID_HEADER, requestId);
        }

        if (template.headers().get("Content-Type") == null) {
            template.header("Content-Type", "application/json");
        }
    }
}
