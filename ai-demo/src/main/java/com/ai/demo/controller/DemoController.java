package com.ai.demo.controller;

import com.ai.demo.common.model.ReturnMessage;
import com.ai.demo.service.DemoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 示例控制器：RESTful 风格接口，统一返回 {@link ReturnMessage}
 */
@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private static final Logger log = LoggerFactory.getLogger(DemoController.class);

    private final DemoService demoService;

    public DemoController(DemoService demoService) {
        this.demoService = demoService;
    }

    @GetMapping("/hello")
    public ReturnMessage<Map<String, Object>> hello(
            @RequestParam(value = "name", defaultValue = "world") String name) {
        log.info("收到 hello 请求, name={}", name);
        Map<String, Object> result = demoService.hello(name);
        return ReturnMessage.success(result);
    }

    @PostMapping("/echo")
    public ReturnMessage<Map<String, Object>> echo(@RequestBody Map<String, Object> body) {
        log.info("收到 echo 请求, body={}", body);
        Map<String, Object> result = demoService.echo(body);
        return ReturnMessage.success(result);
    }
}
