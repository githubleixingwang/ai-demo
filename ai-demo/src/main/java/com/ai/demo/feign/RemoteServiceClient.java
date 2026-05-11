package com.ai.demo.feign;

import com.ai.demo.feign.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * OpenFeign 第三方服务调用示例
 */
@FeignClient(name = "remoteService", url = "https://httpbin.org", configuration = FeignConfig.class)
public interface RemoteServiceClient {

    @GetMapping("/get")
    Map<String, Object> get(@RequestParam("name") String name);
}
