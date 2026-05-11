package com.ai.demo.controller;

import com.ai.demo.common.model.ReturnMessage;
import com.ai.demo.util.JasyptUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Jasypt 加解密测试接口。
 * <p>
 * 提供明文加密、密文解密两个 GET 接口，便于在配置文件中生成 ENC(...) 密文。
 */
@RestController
@RequestMapping("/api/jasypt")
public class JasyptController {

    private static final Logger log = LoggerFactory.getLogger(JasyptController.class);

    private final JasyptUtil jasyptUtil;

    public JasyptController(JasyptUtil jasyptUtil) {
        this.jasyptUtil = jasyptUtil;
    }

    /**
     * 明文加密为 ENC(...) 密文。
     *
     * @param body {"text": "明文"}
     * @return ENC(密文)
     */
    @PostMapping("/encrypt")
    public ReturnMessage<String> encrypt(@RequestBody Map<String, String> body) {
        String text = body.get("text");
        log.info("收到加密请求, text={}", text);
        String result = jasyptUtil.encrypt(text);
        return ReturnMessage.success(result);
    }

    /**
     * ENC(...) 密文解密为明文。
     *
     * @param body {"text": "ENC(密文)"}
     * @return 明文
     */
    @PostMapping("/decrypt")
    public ReturnMessage<String> decrypt(@RequestBody Map<String, String> body) {
        String text = body.get("text");
        log.info("收到解密请求, text={}", text);
        String result = jasyptUtil.decrypt(text);
        return ReturnMessage.success(result);
    }
}
